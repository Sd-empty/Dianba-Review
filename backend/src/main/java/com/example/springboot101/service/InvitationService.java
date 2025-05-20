package com.example.springboot101.service;

import com.example.springboot101.entity.Invitation;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.repository.InvitationRepository;
import com.example.springboot101.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class InvitationService {
    @Autowired
    private InvitationRepository invitationRepository;

    @Autowired
    private InvitationRecordRepository invitationRecordRepository;

    @Autowired
    private UserRepository userRepository;

    // 为用户生成唯一邀请码
    public String generateInvitationCode(User user) {
        String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Invitation invitation = new Invitation();
        invitation.setUserId(user.getId());
        invitation.setCode(code);
        invitationRepository.save(invitation);
        return code;
    }

    // 校验邀请码有效性
    public boolean validateInvitation(String code, Long inviteeId) {
        Optional<Invitation> invitationOpt = invitationRepository.findByCode(code);
        if (invitationOpt.isEmpty()) return false;
        Long inviterId = invitationOpt.get().getUserId();
        // 检查是否使用自己的邀请码
        if (inviterId.equals(inviteeId)) throw new IllegalArgumentException("不能使用自己的邀请码");
        // 检查是否已存在邀请记录
        return !invitationRecordRepository.existsByInviteeId(inviteeId);
    }

    // InvitationService.java 新增方法
    public String getOrGenerateCode(Long userId) {
        Optional<Invitation> invitationOpt = invitationRepository.findByUserId(userId);
        if (invitationOpt.isPresent()) {
            return invitationOpt.get().getCode();
        } else {
            // 生成唯一邀请码并保存
            String code = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            Invitation invitation = new Invitation();
            invitation.setUserId(userId);
            invitation.setCode(code);
            invitationRepository.save(invitation);
            return code;
        }
    }

    public Long getInviterId(String code) {
        return invitationRepository.findByCode(code)
                .map(Invitation::getUserId)
                .orElseThrow(() -> new IllegalArgumentException("无效的邀请码"));
    }
}

