package com.example.springboot101.controller;

import com.example.springboot101.dto.InvitationRecordDto;
import com.example.springboot101.dto.CouponDto; // 添加这行
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.service.InvitationService;
import com.example.springboot101.service.RewardService;
import org.slf4j.Logger; // 添加这行
import org.slf4j.LoggerFactory; // 添加这行
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
    
    private static final Logger log = LoggerFactory.getLogger(InvitationController.class); // 添加这行
    
    @Autowired
    private InvitationService invitationService;

    // @Autowired
    // private InvitationRecordRepository invitationRecordRepository; // Controller不应直接访问Repository

    @Autowired
    private RewardService rewardService; // 假设RewardService存在且已注入

    @GetMapping("/my-code")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyInvitationCode(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户未认证");
        }
        String code = invitationService.getOrGenerateCode(user);
        return ResponseEntity.ok(Map.of("code", code));
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response submitInvitationCode(
            @AuthenticationPrincipal User invitee,
            @RequestBody InvitationRequest request
    ) {
        if (invitee == null) {
            return new Response(HttpStatus.UNAUTHORIZED.value(), "用户未认证");
        }
        boolean isValid = invitationService.validateInvitation(request.getCode(), invitee, request.getOrderAmount());
        if (!isValid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "邀请码无效或不满足条件");
        }

        Long inviterId = invitationService.getInviterId(request.getCode());
        if (inviterId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "无法找到邀请人");
        }

        InvitationRecord record = new InvitationRecord();
        record.setInviterId(inviterId);
        record.setInviteeId(invitee.getId());
        record.setOrderId(request.getOrderId());
        record.setOrderAmount(request.getOrderAmount());
        if (request.getOrderTimestamp() != null) {
            record.setOrderTimestamp(LocalDateTime.ofInstant(Instant.ofEpochMilli(request.getOrderTimestamp()), ZoneOffset.UTC));
        }
        record.setValid(true);
        // 保存操作应该在Service层完成，这里为了快速修复暂时保留，但建议移到Service
        // invitationRecordRepository.save(record); // 应该通过Service保存
        // 假设 InvitationService 有一个方法来创建邀请记录
        // invitationService.createInvitationRecord(record); 
        // 暂时直接保存，但这不是最佳实践
         invitationService.createInvitationRecord(record); // 假设有这个方法，或者您需要添加它

        rewardService.checkAndIssueReward(record.getInviterId());

        return new Response(200, "邀请码绑定成功");
    }

    @GetMapping("/my-records")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyInvitationRecords(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new Response(HttpStatus.UNAUTHORIZED.value(), "用户未登录", null));
        }
        
        try {
            List<InvitationRecordDto> records = invitationService.getInvitationRecordsByInviter(user.getId());
            return ResponseEntity.ok(new Response(HttpStatus.OK.value(), "获取邀请记录成功", records));
        } catch (Exception e) {
            log.error("获取邀请记录失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Response(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取邀请记录失败", null));
        }
    }

    @GetMapping("/my-rewards")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> getMyRewardCoupons(@AuthenticationPrincipal User user) {
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new Response(HttpStatus.UNAUTHORIZED.value(), "用户未认证", null));
        }
        
        try {
            log.info("用户 {} 请求获取奖励券", user.getId());
            List<CouponDto> rewards = rewardService.getRewardCouponsForUser(user.getId());
            log.info("成功获取 {} 张奖励券", rewards.size());
            return ResponseEntity.ok(new Response(HttpStatus.OK.value(), "获取奖励券成功", rewards));
        } catch (Exception e) {
            log.error("获取奖励券失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new Response(HttpStatus.INTERNAL_SERVER_ERROR.value(), "获取奖励失败，请稍后再试", null));
        }
    }

    public static class InvitationRequest {
        private String code;
        private Long orderId;
        private Double orderAmount;
        private Long orderTimestamp; // 毫秒级时间戳

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public Long getOrderId() { return orderId; }
        public void setOrderId(Long orderId) { this.orderId = orderId; }
        public Double getOrderAmount() { return orderAmount; }
        public void setOrderAmount(Double orderAmount) { this.orderAmount = orderAmount; }
        public Long getOrderTimestamp() { return orderTimestamp; }
        public void setOrderTimestamp(Long orderTimestamp) { this.orderTimestamp = orderTimestamp; }
    }

    public static class Response {
        private int code;
        private String message;
        private Object data;

        public Response(int code, String message) {
            this.code = code;
            this.message = message;
        }
        public Response(int code, String message, Object data) {
            this.code = code;
            this.message = message;
            this.data = data;
        }
        public int getCode() { return code; }
        public void setCode(int code) { this.code = code; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}
