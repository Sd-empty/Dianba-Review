package com.example.springboot101.controller;

import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.service.InvitationService;
import com.example.springboot101.service.RewardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/invitations")
public class InvitationController {
    @Autowired
    private InvitationService invitationService;

    @Autowired
    private InvitationRecordRepository invitationRecordRepository;

    @Autowired
    private RewardService rewardService;

    // 获取用户的邀请码
    @GetMapping("/{userId}/code")
    public ResponseEntity<?> getInvitationCode(@PathVariable Long userId) {
        String code = invitationService.getOrGenerateCode(userId);
        return ResponseEntity.ok(Map.of("code", code));
    }

    // 提交邀请码（新用户下单时调用）
    // InvitationController.java 修改后的方法
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response submitInvitationCode(
            @AuthenticationPrincipal User user, // 当前登录用户（被邀请人）
            @RequestBody InvitationRequest request
    ) {
        // 1. 校验邀请码有效性
        boolean isValid = invitationService.validateInvitation(request.getCode(), user.getId());
        if (!isValid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "邀请码无效");
        }

        // 2. 记录有效邀请（需关联订单）
        InvitationRecord record = new InvitationRecord();
        record.setInviterId(invitationService.getInviterId(request.getCode()));
        record.setInviteeId(user.getId()); // 从当前用户获取被邀请人ID
        record.setOrderId(request.getOrderId());
        record.setValid(true);
        invitationRecordRepository.save(record);

        // 3. 触发奖励检查
        rewardService.checkAndIssueReward(record.getInviterId());

        return new Response(200, "邀请码绑定成功");
    }

    // InvitationRequest.java（补充字段）
    public class InvitationRequest {
        private String code;
        private Long orderId; // 订单ID由前端传入
        // Getter & Setter
        // Getter & Setter
        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public Long getOrderId() {
            return orderId;
        }

        public void setOrderId(Long orderId) {
            this.orderId = orderId;
        }
    }
}
