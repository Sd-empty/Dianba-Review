package com.example.springboot101.service;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.CouponStatus;
import com.example.springboot101.entity.User;
import com.example.springboot101.entity.UserCoupon;
import com.example.springboot101.repository.CouponRepository;
import com.example.springboot101.repository.UserCouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CouponService {

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    // 用户领取新人券
    public UserCoupon claimNewbieCoupon(User user, String couponTitle) {
        // 1. 查询优惠券模板
        Coupon coupon = couponRepository.findByTitle(couponTitle);

        // 2. 校验领取限制（如总量、每人限领）
        if (userCouponRepository.countByUserIdAndCouponId(user.getId(), coupon.getId()) >= 1) {
            throw new RuntimeException("每人限领一张");
        }

        // 3. 创建用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUser(user);
        userCoupon.setCoupon(coupon);
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCoupon.setExpireAt(LocalDateTime.now().plusDays(7)); // 7天后过期
        return userCouponRepository.save(userCoupon);
    }
}