package com.example.springboot101.repository;

import com.example.springboot101.entity.InvitationRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InvitationRecordRepository extends JpaRepository<InvitationRecord, Long> {
    List<InvitationRecord> findByInviterId(Long inviterId);
    Optional<InvitationRecord> findByInviteeId(Long inviteeId);
    boolean existsByInviteeId(Long inviteeId);
    List<InvitationRecord> findByInviterIdAndIsValid(Long inviterId, boolean isValid);
    long countByInviterId(Long inviterId);
    long countByInviterIdAndIsValid(Long inviterId, boolean isValid);
    boolean existsByInviteeIdAndIsValid(Long inviteeId, boolean isValid); // 新增方法
    List<InvitationRecord> findByInviterIdOrderByCreatedAtDesc(Long inviterId); // 添加此方法
}