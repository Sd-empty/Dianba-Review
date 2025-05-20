package com.example.springboot101.service;

import com.example.springboot101.entity.CouponType;
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.repository.InvitationRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RewardService {
    @Autowired
    private InvitationRecordRepository recordRepository;

    @Autowired
    private CouponService couponService;

    // 检查并发放奖励券
    @Transactional
    public void checkAndIssueReward(Long inviterId) {
        List<InvitationRecord> validRecords = recordRepository.findByInviterIdAndIsValid(inviterId, true);
        if (validRecords.size() % 2 == 0) {
            // 每成功邀请2人发放奖励券
            couponService.issueRewardCoupon(inviterId, CouponType.TARGET, BigDecimal.valueOf(20));
        }
    }
}