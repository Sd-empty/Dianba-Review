package com.example.springboot101.service;

import com.example.springboot101.entity.*;
import com.example.springboot101.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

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
        Coupon template = couponRepository.findByType(type.name())
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("无效券类型"));

        // 校验总量限制
        if (template.getTotalQuota() != null &&
                userCouponRepository.countByCouponId(template.getId()) >= template.getTotalQuota()) {
            throw new IllegalStateException("优惠券已领完");
        }

        // 创建用户券关系
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(user.getId());
        userCoupon.setCouponId(template.getId());
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCouponRepository.save(userCoupon);
    }

    /**
     * 查询用户卡包
     * @param userId 用户ID
     * @return 用户持有的优惠券列表
     */
    public List<UserCoupon> getUserCoupons(Long userId) {
        return userCouponRepository.findAvailableCoupons(userId);
    }
}