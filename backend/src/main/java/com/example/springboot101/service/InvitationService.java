package com.example.springboot101.service;

import com.example.springboot101.dto.InvitationRecordDto;
import com.example.springboot101.entity.Invitation;
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.repository.InvitationRepository;
import com.example.springboot101.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // 新增导入

import java.time.LocalDateTime; 
import java.time.Instant; // 新增导入
import java.time.ZoneOffset; // 新增导入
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
    private InvitationRepository invitationRepository; 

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

    /**
     * 校验邀请码和订单是否满足邀请条件
     * @param code 邀请码
     * @param invitee 被邀请人 (当前下单用户)
     * @param orderAmount 订单实付金额
     * @return 如果校验通过，返回邀请人ID，否则返回 null 或抛出异常
     */
    public Long validateAndGetInviterId(String code, User invitee, Double orderAmount) {
        Optional<Invitation> invitationOpt = invitationRepository.findByCode(code);
        if (invitationOpt.isEmpty()) {
            log.warn("Attempted to use non-existent invitation code: {}", code);
            return null; // 邀请码不存在
        }
        Invitation invitation = invitationOpt.get();
        Long inviterId = invitation.getUserId();

        if (invitee == null || invitee.getId() == null) {
            log.warn("Invitee information is incomplete.");
            return null; // 被邀请人信息不完整
        }

        // 1. 用户不能邀请自己 (使用自己的邀请码)
        if (inviterId.equals(invitee.getId())) {
            log.warn("User {} attempted to use their own invitation code.", invitee.getUsername());
            return null;
        }

        // 2. 订单金额必须大于10元
        if (orderAmount == null || orderAmount <= 10) {
            log.warn("Order amount {} for invitee {} does not meet the minimum requirement.", orderAmount, invitee.getUsername());
            return null;
        }

        // 3. 被邀请人是否已存在有效的邀请记录 (一个被邀请人只能被成功邀请一次)
        // isValid 字段在 InvitationRecord 中默认为 false，在成功创建后设置为 true
        if (invitationRecordRepository.existsByInviteeIdAndIsValid(invitee.getId(), true)) {
            log.warn("Invitee {} already has a valid invitation record.", invitee.getUsername());
            return null;
        }
        // 也可以检查是否存在任何 inviteeId 的记录，如果业务规定一个用户只能被邀请一次，无论成功与否
        // if (invitationRecordRepository.existsByInviteeId(invitee.getId())) {
        //     return null;
        // }

        return inviterId; // 所有条件满足，返回邀请人ID
    }

    // getInviterId 方法可以移除，因为 validateAndGetInviterId 已经包含了获取ID的逻辑
    // public Long getInviterId(String code) { ... }

    @Transactional // 确保操作的原子性
    public InvitationRecord createAndSaveInvitationRecord(Long inviterId, User invitee, Long orderId, Double orderAmount, Long orderTimestampMillis) {
        InvitationRecord record = new InvitationRecord();
        record.setInviterId(inviterId);
        record.setInviteeId(invitee.getId());
        record.setOrderId(orderId);
        record.setOrderAmount(orderAmount);
        if (orderTimestampMillis != null) {
            record.setOrderTimestamp(LocalDateTime.ofInstant(Instant.ofEpochMilli(orderTimestampMillis), ZoneOffset.UTC));
        }
        record.setValid(true); // 标记为有效邀请
        record.setCreatedAt(LocalDateTime.now());

        log.info("Attempting to create invitation record for inviter: {}, invitee: {}, orderId: {}", inviterId, invitee.getId(), orderId);
        try {
            InvitationRecord savedRecord = invitationRecordRepository.save(record);
            log.info("Successfully saved invitation record with ID: {}", savedRecord.getId());
            return savedRecord;
        } catch (Exception e) {
            log.error("Error saving invitation record for inviter: {}, invitee: {}, orderId: {}: {}", inviterId, invitee.getId(), orderId, e.getMessage(), e);
            // 根据实际情况决定是否抛出自定义异常或让 Spring 的 DataAccessException 传播
            throw new RuntimeException("创建邀请记录失败", e); 
        }
    }
    
    // getInvitationRecordsByInviter 方法保持不变，它用于展示邀请记录
    public List<InvitationRecordDto> getInvitationRecordsByInviter(Long inviterId) { // 取消注释
        List<InvitationRecord> records = invitationRecordRepository.findByInviterIdOrderByCreatedAtDesc(inviterId);
        return records.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private InvitationRecordDto convertToDto(InvitationRecord record) {
        InvitationRecordDto dto = new InvitationRecordDto();
        dto.setId(record.getId());
        dto.setInviterId(record.getInviterId());
        dto.setInviteeId(record.getInviteeId());
        
        // 获取被邀请用户的用户名
        try {
            userRepository.findById(record.getInviteeId()).ifPresent(user -> {
                dto.setInviteeUsername(user.getUsername());
            });
        } catch (Exception e) {
            log.warn("获取用户名失败，用户ID: {}", record.getInviteeId(), e);
            dto.setInviteeUsername("未知用户");
        }
        
        dto.setOrderId(record.getOrderId());
        dto.setOrderAmount(record.getOrderAmount());
        dto.setOrderTimestamp(record.getOrderTimestamp());
        dto.setCreatedAt(record.getCreatedAt());
        dto.setIsValid(record.isValid());
        return dto;
    }

    // createInvitationRecord 方法被 createAndSaveInvitationRecord 替代，可以移除
    // public InvitationRecord createInvitationRecord(InvitationRecord record) { ... }
}


