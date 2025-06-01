package com.example.springboot101.service;

import com.example.springboot101.dto.InvitationRecordDto;
import com.example.springboot101.entity.Invitation; // 使用现有的 Invitation 实体
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.repository.InvitationRepository; // 使用 InvitationRepository
import com.example.springboot101.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime; // 确保导入
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class InvitationService {
    private static final Logger log = LoggerFactory.getLogger(InvitationService.class);
    @Autowired
    private InvitationRepository invitationRepository; // 使用 InvitationRepository

    @Autowired
    private InvitationRecordRepository invitationRecordRepository;

    @Autowired
    private UserRepository userRepository;

    private String generateUniqueCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public String getOrGenerateCode(User user) {
        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException("用户信息不完整，无法生成或获取邀请码");
        }
        Long userId = user.getId();
        Optional<Invitation> invitationOpt = invitationRepository.findByUserId(userId);
        if (invitationOpt.isPresent()) {
            return invitationOpt.get().getCode();
        } else {
            String code = generateUniqueCode();
            Invitation newInvitation = new Invitation();
            newInvitation.setUserId(userId);
            newInvitation.setCode(code);
            newInvitation.setCreatedAt(LocalDateTime.now()); // 设置创建时间
            invitationRepository.save(newInvitation);
            return code;
        }
    }

    public boolean validateInvitation(String code, User invitee, Double orderAmount) {
        Optional<Invitation> invitationOpt = invitationRepository.findByCode(code);
        if (invitationOpt.isEmpty()) {
            return false; // 邀请码不存在
        }
        Invitation invitation = invitationOpt.get();
        if (invitee == null || invitee.getId() == null) {
            return false; // 被邀请人信息不完整
        }
        // 1. 用户不能邀请自己
        if (invitation.getUserId().equals(invitee.getId())) {
            return false;
        }
        // 2. 订单金额必须大于10元
        if (orderAmount == null || orderAmount <= 10) {
            return false;
        }
        // 3. 被邀请人是否已存在有效的邀请记录 (一个被邀请人只能被成功邀请一次)
        if (invitationRecordRepository.existsByInviteeIdAndIsValid(invitee.getId(), true)) {
            return false;
        }
        return true;
    }

    public Long getInviterId(String code) {
        return invitationRepository.findByCode(code)
                .map(Invitation::getUserId)
                .orElseThrow(() -> new IllegalArgumentException("无效的邀请码"));
    }

    public List<InvitationRecordDto> getInvitationRecordsByInviter(Long inviterId) {
        List<InvitationRecord> records = invitationRecordRepository.findByInviterIdAndIsValid(inviterId, true);
        return records.stream().map(record -> {
            User invitee = userRepository.findById(record.getInviteeId()).orElse(null);
            String inviteeUsername = invitee != null ? invitee.getUsername() : "未知用户";
            return new InvitationRecordDto(
                record.getId(),
                record.getInviterId(),
                record.getInviteeId(),
                inviteeUsername,
                record.getOrderId(),
                record.getOrderAmount(),
                record.getOrderTimestamp(),
                record.isValid(),
                record.getCreatedAt()
            );
        }).collect(Collectors.toList());
    }

    public InvitationRecord createInvitationRecord(InvitationRecord record) {
        log.info("Attempting to create invitation record: {}", record);
        try {
            InvitationRecord savedRecord = invitationRecordRepository.save(record);
            log.info("Successfully saved invitation record with ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            log.error("Error saving invitation record: {}", record, e);
            throw e; // 或者根据业务需求处理异常
        }
    }
}

