package com.example.springboot101.service;

import com.example.springboot101.entity.*;
import com.example.springboot101.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;

/**
 * 优惠券管理服务实现
 * <p>
 * 处理优惠券发放、查询等业务，包含新人券发放限制校验
 * </p>
 *
 * @author YourName
 */
@Service
public class CouponService {

    @Autowired
    private CouponRepository couponRepository;
    @Autowired
    private UserCouponRepository userCouponRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private UserRepository userRepository; // 确保注入 UserRepository，如果需要获取用户信息

    /**
     * 发放新人优惠券
     * @param user 目标用户
     * @param type 优惠券类型
     * @throws IllegalStateException 当用户不符合领取条件时抛出
     */
    @Transactional
    public void claimNewUserCoupon(User user, CouponType type) {
        // 校验是否首单用户
        if (orderRepository.existsByUserId(user.getId())) {
            throw new IllegalStateException("非新用户");
        }

        // 获取券模板并校验发放限制
        Coupon template = couponRepository.findByType(type)
                .stream()
                .filter(Coupon::getIsForNewUser) // 只筛选新人券
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效券类型"));

        // 校验总量限制
        if (template.getTotalQuota() != null &&
                userCouponRepository.countByCouponId(template.getId()) >= template.getTotalQuota()) {
            throw new IllegalStateException("优惠券已领完");
        }

        // 校验用户是否已领取过该券
        if (template.getUserLimit() != null && template.getUserLimit() > 0) {
            long userClaimedCount = userCouponRepository.countByUserIdAndCouponId(user.getId(), template.getId());
            if (userClaimedCount >= template.getUserLimit()) {
                throw new IllegalStateException("已达到每人领取上限");
            }
        }

        // 创建用户券关系
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(user.getId());
        userCoupon.setCouponId(template.getId());
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        
        // 计算过期时间
        if (template.getValidHours() != null) {
            userCoupon.setExpireTime(LocalDateTime.now().plusHours(template.getValidHours()));
        } else if (template.getExpireTime() != null) {
            userCoupon.setExpireTime(template.getExpireTime());
        }
        
        userCouponRepository.save(userCoupon);
    }

    /**
     * 查询用户卡包
     * @param userId 用户ID
     * @return 用户持有的优惠券列表
     */
    public List<Map<String, Object>> getUserCoupons(Long userId) {
        List<UserCoupon> userCoupons = userCouponRepository.findByUserId(userId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (UserCoupon userCoupon : userCoupons) {
            Map<String, Object> couponMap = new HashMap<>();
            couponMap.put("id", userCoupon.getId());
            couponMap.put("userId", userCoupon.getUserId());
            couponMap.put("couponId", userCoupon.getCouponId());
            couponMap.put("status", userCoupon.getStatus());
            couponMap.put("claimTime", userCoupon.getClaimTime());
            couponMap.put("expireTime", userCoupon.getExpireTime());
            
            // 获取优惠券详情
            Coupon coupon = couponRepository.findById(userCoupon.getCouponId()).orElse(null);
            if (coupon != null) {
                Map<String, Object> couponData = new HashMap<>();
                couponData.put("title", coupon.getTitle());
                couponData.put("description", coupon.getDescription());
                couponData.put("type", coupon.getType());
                couponData.put("threshold", coupon.getThreshold());
                couponData.put("maxDiscount", coupon.getMaxDiscount());
                couponData.put("discountRate", coupon.getDiscountRate());
                couponData.put("applicableCategory", coupon.getApplicableCategory());
                couponData.put("applicableMerchant", coupon.getApplicableMerchant());
                
                couponMap.put("couponData", couponData);
            }
            
            result.add(couponMap);
        }
        
        return result;
    }

    /**
     * 获取可用的新人优惠券列表
     * @param userId 用户ID，用于检查是否为新用户
     * @return 可供领取的优惠券模板列表
     */
    public List<Map<String, Object>> getAvailableNewUserCoupons(Long userId) {
        // 检查是否为新用户
        boolean isNewUser = !orderRepository.existsByUserId(userId);
        
        if (!isNewUser) {
            return List.of(); // 非新用户返回空列表
        }
        
        // 获取所有新人优惠券模板
        List<Coupon> allCoupons = couponRepository.findByIsForNewUser(true);
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 过滤出可用的优惠券（未超过发放总量的）
        for (Coupon coupon : allCoupons) {
            int claimedCount = userCouponRepository.countByCouponId(coupon.getId());
            int remainingQuantity = coupon.getTotalQuota() == null ? Integer.MAX_VALUE : coupon.getTotalQuota() - claimedCount;
            int userClaimedCount = userCouponRepository.countByUserIdAndCouponId(userId, coupon.getId());
            boolean userCanClaim = coupon.getUserLimit() == null || userClaimedCount < coupon.getUserLimit();

            if (remainingQuantity > 0 && userCanClaim) {
                Map<String, Object> couponMap = new HashMap<>();
                couponMap.put("id", coupon.getId());
                couponMap.put("couponId", coupon.getId()); // 新增这一行，兼容前端
                couponMap.put("title", coupon.getTitle());
                couponMap.put("description", coupon.getDescription());
                couponMap.put("type", coupon.getType());
                couponMap.put("threshold", coupon.getThreshold());
                couponMap.put("maxDiscount", coupon.getMaxDiscount());
                couponMap.put("discountRate", coupon.getDiscountRate());
                couponMap.put("validHours", coupon.getValidHours());
                couponMap.put("expiryValue", coupon.getValidHours());
                couponMap.put("expiryType", "HOURS");
                couponMap.put("totalQuota", coupon.getTotalQuota());
                couponMap.put("userLimit", coupon.getUserLimit());
                couponMap.put("remainingQuantity", remainingQuantity);

                result.add(couponMap);
            }
        }
        
        return result;
    }
    /**
     * 新增：按券ID发放新人券
     */
    @Transactional
    public void claimNewUserCouponById(User user, Long couponId) {
        // 校验是否首单用户
        if (orderRepository.existsByUserId(user.getId())) {
            throw new IllegalStateException("非新用户");
        }
        Coupon template = couponRepository.findById(couponId)
                .filter(Coupon::getIsForNewUser)
                .orElseThrow(() -> new IllegalArgumentException("无效券ID"));

        // 校验总量限制
        if (template.getTotalQuota() != null &&
                userCouponRepository.countByCouponId(template.getId()) >= template.getTotalQuota()) {
            throw new IllegalStateException("优惠券已领完");
        }
        // 校验用户是否已领取过该券
        if (template.getUserLimit() != null && template.getUserLimit() > 0) {
            long userClaimedCount = userCouponRepository.countByUserIdAndCouponId(user.getId(), template.getId());
            if (userClaimedCount >= template.getUserLimit()) {
                throw new IllegalStateException("已达到每人领取上限");
            }
        }
        // 创建用户券关系
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(user.getId());
        userCoupon.setCouponId(template.getId());
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        if (template.getValidHours() != null) {
            userCoupon.setExpireTime(LocalDateTime.now().plusHours(template.getValidHours()));
        } else if (template.getExpireTime() != null) {
            userCoupon.setExpireTime(template.getExpireTime());
        }
        userCouponRepository.save(userCoupon);
    }


    // CouponService.java 新增方法
    /**
     * 发放邀请奖励优惠券
     * @param userId 邀请人ID
     */
    @Transactional
    public void issueInvitationRewardCoupon(Long userId) {
        // 检查用户是否存在，如果需要
        // User inviter = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("邀请人不存在"));

        // 定义奖励券的属性
        String couponTitle = "邀请好友奖励券";
        BigDecimal discountAmount = BigDecimal.valueOf(20); // 20元
        // 检查是否已存在同名奖励券模板，避免重复创建
        Coupon rewardCouponTemplate = couponRepository.findByTitle(couponTitle)
                .orElseGet(() -> {
                    Coupon newTemplate = Coupon.builder()
                            .setTitle(couponTitle)
                            .setDescription("成功邀请好友下单获得的奖励，无门槛使用")
                            .setType(CouponType.INVITATION_REWARD) // 使用新的类型
                            .setThreshold(BigDecimal.ZERO) // 无门槛
                            .setMaxDiscount(discountAmount) // 抵扣金额，对于固定金额券，也可以用 fixedPrice
                            // .setFixedPrice(discountAmount) // 如果类型设计为TARGET，则用这个
                            .setValidHours(7 * 24) // 7天有效
                            .setTotalQuota(null) // 不限制总量，或根据业务设置
                            .setUserLimit(null)  // 不限制单用户领取次数，或根据业务设置
                            .setIsForNewUser(false)
                            .build();
                    return couponRepository.save(newTemplate);
                });

        // 创建用户券关系
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(rewardCouponTemplate.getId());
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCoupon.setExpireTime(LocalDateTime.now().plusHours(rewardCouponTemplate.getValidHours()));

        userCouponRepository.save(userCoupon);
    }

    // 原有的 issueRewardCoupon 方法可能需要调整或移除，取决于其原有用途
    // 如果原来的 issueRewardCoupon 是通用的，可以保留并让新的 issueInvitationRewardCoupon 调用它，或者根据参数区分
    // 为了清晰，这里我们假设 issueInvitationRewardCoupon 是专门为邀请奖励设计的
    // public void issueRewardCoupon(Long inviterId, CouponType type, BigDecimal amount) { ... }
    /**
     * 发放奖励券（由邀请任务触发）
     * @param userId 用户ID
     * @param type 优惠券类型
     * @param amount 固定金额（针对TARGET类型）
     */
    @Transactional
    public void issueRewardCoupon(Long userId, CouponType type, BigDecimal amount) {
        // 根据类型创建临时优惠券模板（或从数据库读取预设模板）
        Coupon template = new Coupon();
        template.setTitle("邀请任务奖励券");
        template.setType(type);
        template.setFixedPrice(amount); // 针对TARGET类型
        template.setValidHours(168); // 7天有效
        template.setTotalQuota(1); // 总量限制为1
        template.setUserLimit(1); // 每人限领1张
        template.setIsForNewUser(false); // 非新人券
        couponRepository.save(template);

        // 创建用户券关系
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(template.getId());
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCoupon.setExpireTime(LocalDateTime.now().plusHours(168));
        userCouponRepository.save(userCoupon);
    }
}