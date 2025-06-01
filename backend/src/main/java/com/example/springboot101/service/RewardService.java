package com.example.springboot101.service;

import com.example.springboot101.entity.CouponType;
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.entity.Coupon; // 假设您有 Coupon 实体
import com.example.springboot101.repository.CouponRepository; // 假设您有 CouponRepository
import java.util.Collections; // 用于空列表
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

    @Autowired
    private CouponRepository couponRepository; // 假设注入 CouponRepository

    // 检查并发放奖励券
    @Transactional
    public void checkAndIssueReward(Long inviterId) {
        List<InvitationRecord> validRecords = recordRepository.findByInviterIdAndIsValid(inviterId, true);
        if (validRecords.size() % 2 == 0) {
            // 每成功邀请2人发放奖励券
            couponService.issueRewardCoupon(inviterId, CouponType.TARGET, BigDecimal.valueOf(20));
        }
    }

    public List<Coupon> getRewardCouponsForUser(Long userId) {
        // 实现查询用户奖励券的逻辑
        // 例如: return couponRepository.findByUserIdAndType(userId, CouponType.REWARD); // 假设有这样的查询方法
        // 或者更复杂的逻辑来识别哪些是奖励券
        // 如果暂时没有具体实现，可以返回空列表以避免编译错误
        return Collections.emptyList(); 
    }
}