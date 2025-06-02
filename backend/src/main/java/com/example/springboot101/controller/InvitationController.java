package com.example.springboot101.controller;

import com.example.springboot101.dto.InvitationRecordDto;
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.InvitationRecordRepository; // 可以移除，因为controller不直接用
import com.example.springboot101.service.InvitationService;
import com.example.springboot101.service.RewardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger log = LoggerFactory.getLogger(InvitationController.class);
    
    @Autowired
    private InvitationService invitationService;

    @Autowired
    private RewardService rewardService;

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
    public ResponseEntity<?> submitInvitation( // 方法名可以更清晰，例如 submitInvitation
            @AuthenticationPrincipal User invitee, // 当前下单用户即为被邀请人
            @RequestBody InvitationRequest request // 前端发送的请求体
    ) {
        if (invitee == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new Response(HttpStatus.UNAUTHORIZED.value(), "用户未认证"));
        }

        if (request.getCode() == null || request.getCode().trim().isEmpty()) {
             return ResponseEntity.badRequest().body(new Response(HttpStatus.BAD_REQUEST.value(), "邀请码不能为空"));
        }
        if (request.getOrderId() == null) {
            return ResponseEntity.badRequest().body(new Response(HttpStatus.BAD_REQUEST.value(), "订单ID不能为空"));
        }
        if (request.getOrderAmount() == null) {
            return ResponseEntity.badRequest().body(new Response(HttpStatus.BAD_REQUEST.value(), "订单金额不能为空"));
        }
        // orderTimestamp 是可选的，但推荐提供

        Long inviterId = invitationService.validateAndGetInviterId(request.getCode(), invitee, request.getOrderAmount());

        if (inviterId == null) {
            // validateAndGetInviterId 内部已经记录了具体原因，这里返回通用错误信息
            return ResponseEntity.badRequest().body(new Response(HttpStatus.BAD_REQUEST.value(), "邀请码无效或不满足使用条件"));
        }

        try {
            InvitationRecord savedRecord = invitationService.createAndSaveInvitationRecord(
                    inviterId,
                    invitee,
                    request.getOrderId(),
                    request.getOrderAmount(),
                    request.getOrderTimestamp()
            );

            // 成功创建邀请记录后，检查并尝试发放奖励
            rewardService.checkAndIssueReward(inviterId);

            return ResponseEntity.ok(new Response(HttpStatus.OK.value(), "邀请成功", Map.of("invitationRecordId", savedRecord.getId())));
        } catch (RuntimeException e) {
            // Log error e (已经在Service层记录)
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new Response(HttpStatus.INTERNAL_SERVER_ERROR.value(), "处理邀请失败，请稍后再试"));
        } catch (Exception e) {
            // 其他意外异常
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new Response(HttpStatus.INTERNAL_SERVER_ERROR.value(), "发生未知错误"));
        }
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
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户未认证");
        }
        try {
            // Object rewards = rewardService.getRewardCouponsForUser(user.getId()); // 旧的返回类型
            List<Map<String, Object>> rewards = rewardService.getRewardCouponsForUser(user.getId()); // 新的返回类型
            return ResponseEntity.ok(rewards);
        } catch (Exception e) {
            // Log error e
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取奖励失败，请稍后再试");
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
