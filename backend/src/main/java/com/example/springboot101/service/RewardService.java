package com.example.springboot101.service;

import com.example.springboot101.entity.CouponType;
import com.example.springboot101.entity.InvitationRecord;
import com.example.springboot101.repository.InvitationRecordRepository;
import com.example.springboot101.entity.Coupon; 
import com.example.springboot101.repository.CouponRepository;
import com.example.springboot101.entity.UserCoupon; // 新增导入
import com.example.springboot101.repository.UserCouponRepository; // 新增导入
import java.util.Collections; 
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map; // 新增导入
import java.util.HashMap; // 新增导入
import java.util.stream.Collectors; // 新增导入

@Service
public class RewardService {
    @Autowired
    private InvitationRecordRepository recordRepository;

    @Autowired
    private CouponService couponService;

    @Autowired
    private CouponRepository couponRepository; // 取消注释或添加声明和注入

    @Autowired
    private UserCouponRepository userCouponRepository; // 新增声明和注入

    // 检查并发放奖励券
    @Transactional
    public void checkAndIssueReward(Long inviterId) {
        // 1. 查询邀请人所有有效的邀请记录
        long validInvitationCount = recordRepository.countByInviterIdAndIsValid(inviterId, true);

        // 2. 查询该邀请人已经因为邀请获得的奖励券数量 (需要 UserCouponRepository 支持按用户和券类型查询)
        // 或者，更简单的方式是，每次满足条件就发，不精确控制是否已发过对应批次的奖励
        // 这里我们采用简单方式：只要满足2的倍数就发。如果需要更精确控制，例如避免重复发放同一批次的奖励，逻辑会更复杂。

        if (validInvitationCount > 0 && validInvitationCount % 2 == 0) {
            // 每成功邀请2人发放奖励券
            // 在此之前，可以检查是否针对这第 N*2 个邀请已经发放过奖励，避免重复发放
            // 例如，可以记录已发放奖励的邀请数量里程碑
            // 此处简化处理，直接发放
            couponService.issueInvitationRewardCoupon(inviterId);
        }
    }

    public List<Map<String, Object>> getRewardCouponsForUser(Long userId) { // 返回 Map 列表以包含更多信息
        List<Coupon> rewardCouponTemplates = couponRepository.findByType(CouponType.INVITATION_REWARD);
        if (rewardCouponTemplates.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> rewardCouponTemplateIds = rewardCouponTemplates.stream()
                                                .map(Coupon::getId)
                                                .collect(Collectors.toList());

        List<UserCoupon> userRewardCoupons = userCouponRepository.findByUserIdAndCouponIdIn(userId, rewardCouponTemplateIds);
        
        // 将 UserCoupon 和 Coupon 信息组合成前端需要的格式
        return userRewardCoupons.stream().map(uc -> {
            Coupon template = rewardCouponTemplates.stream()
                                .filter(t -> t.getId().equals(uc.getCouponId()))
                                .findFirst().orElse(null);
            Map<String, Object> couponDetail = new HashMap<>();
            couponDetail.put("userCouponId", uc.getId());
            couponDetail.put("status", uc.getStatus());
            couponDetail.put("claimTime", uc.getClaimTime());
            couponDetail.put("expireTime", uc.getExpireTime());
            if (template != null) {
                couponDetail.put("title", template.getTitle());
                couponDetail.put("description", template.getDescription());
                couponDetail.put("discountAmount", template.getMaxDiscount()); // 或 fixedPrice
            }
            return couponDetail;
        }).collect(Collectors.toList());
    }
}