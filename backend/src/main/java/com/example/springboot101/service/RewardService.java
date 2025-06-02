package com.example.springboot101.service;

import com.example.springboot101.dto.CouponDto; // 添加这行导入
import com.example.springboot101.entity.CouponType;
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.entity.Coupon;
import com.example.springboot101.repository.CouponRepository;
import java.util.Collections;
import com.example.springboot101.entity.UserCoupon;
import com.example.springboot101.repository.UserCouponRepository;
import java.util.stream.Collectors;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;

@Service
public class RewardService {
    @Autowired
    private InvitationRecordRepository recordRepository;

    @Autowired
    private CouponService couponService;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    // 检查并发放奖励券
    @Transactional
    public void checkAndIssueReward(Long inviterId) {
        List<InvitationRecord> validRecords = recordRepository.findByInviterIdAndIsValid(inviterId, true);
        if (validRecords.size() % 2 == 0) {
            // 每成功邀请2人发放奖励券
            couponService.issueRewardCoupon(inviterId, CouponType.TARGET, BigDecimal.valueOf(20));
        }
    }

    // 修改返回类型为 List<CouponDto>
    public List<CouponDto> getRewardCouponsForUser(Long userId) {
        try {
            // 查询用户的所有优惠券
            List<UserCoupon> userCoupons = userCouponRepository.findByUserId(userId);
            
            List<CouponDto> rewardCoupons = new ArrayList<>();
            
            for (UserCoupon userCoupon : userCoupons) {
                try {
                    // 通过 couponId 查询券信息，避免懒加载问题
                    Coupon coupon = couponRepository.findById(userCoupon.getCouponId()).orElse(null);
                    
                    if (coupon != null && isRewardCoupon(coupon)) {
                        CouponDto dto = convertToDto(coupon, userCoupon);
                        rewardCoupons.add(dto);
                    }
                } catch (Exception e) {
                    System.err.println("处理券信息失败: " + e.getMessage());
                }
            }
            
            return rewardCoupons;
            
        } catch (Exception e) {
            System.err.println("获取奖励券失败: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    // 判断是否为奖励券
    private boolean isRewardCoupon(Coupon coupon) {
        return coupon.getType() == CouponType.INVITATION_REWARD || 
               (coupon.getTitle() != null && 
                (coupon.getTitle().contains("邀请") || coupon.getTitle().contains("奖励")));
    }
    
    // 将 Coupon 和 UserCoupon 转换为 DTO
    private CouponDto convertToDto(Coupon coupon, UserCoupon userCoupon) {
        CouponDto dto = new CouponDto();
        dto.setId(coupon.getId());
        dto.setTitle(coupon.getTitle());
        dto.setDescription(coupon.getDescription());
        dto.setType(coupon.getType());
        dto.setThreshold(coupon.getThreshold());
        dto.setMaxDiscount(coupon.getMaxDiscount());
        dto.setDiscountRate(coupon.getDiscountRate());
        dto.setFixedPrice(coupon.getFixedPrice());
        dto.setApplicableCategory(coupon.getApplicableCategory());
        dto.setApplicableMerchant(coupon.getApplicableMerchant());
        dto.setExpireTime(coupon.getExpireTime());
        dto.setValidHours(coupon.getValidHours());
        dto.setIsForNewUser(coupon.getIsForNewUser());
        dto.setClaimTime(userCoupon.getClaimTime());
        dto.setStatus(userCoupon.getStatus() != null ? userCoupon.getStatus().toString() : "UNUSED");
        return dto;
    }
}