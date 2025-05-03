package com.example.springboot101.config;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.CouponType;
import com.example.springboot101.entity.CouponStatus;
import com.example.springboot101.entity.UserCoupon;
import com.example.springboot101.repository.CouponRepository;
import com.example.springboot101.repository.UserCouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    @Override
    public void run(String... args) throws Exception {
        // 初始化优惠券模板
        Coupon secKillCoupon = initSecKillCoupon();       // 0.1元秒杀券
        Coupon halfDiscountCoupon = initHalfDiscountCoupon(); // 5折奖励券
        Coupon westernFoodCoupon = initWesternFoodCoupon();    // 西餐减150元券
        Coupon heeTeaCoupon = initHeeTeaCoupon();              // 喜茶免单券
        Coupon sixDiscountCoupon = initSixDiscountCoupon();    // 6折奖励券

        // 为用户关联优惠券（假设用户Amy的ID=1，Bob的ID=2）
        assignCouponToUser(1L, secKillCoupon.getId());
        assignCouponToUser(1L, halfDiscountCoupon.getId());
        assignCouponToUser(1L, westernFoodCoupon.getId());
        assignCouponToUser(2L, heeTeaCoupon.getId());
        assignCouponToUser(2L, sixDiscountCoupon.getId());
    }

    // 初始化：0.1元秒杀券（TARGET类型）
    private Coupon initSecKillCoupon() {
        if (!couponRepository.existsByTitle("0.1元秒杀券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("0.1元秒杀券")
                    .setType(CouponType.TARGET)
                    .setFixedPrice(new BigDecimal("0.1"))     // 固定价格0.1元
                    .setMaxDiscount(new BigDecimal("20"))     // 最高抵扣20元
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("0.1元秒杀券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：5折奖励券（DISCOUNT类型）
    private Coupon initHalfDiscountCoupon() {
        if (!couponRepository.existsByTitle("5折奖励券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("5折奖励券")
                    .setType(CouponType.DISCOUNT)
                    .setDiscountRate(0.5f)    // 5折
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("5折奖励券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：西餐减150元券（FIXED类型）
    private Coupon initWesternFoodCoupon() {
        if (!couponRepository.existsByTitle("西餐减150元券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("西餐减150元券")
                    .setType(CouponType.FIXED)
                    .setMaxDiscount(new BigDecimal("150"))    // 满减150元
                    .setApplicableCategory("西餐")            // 适用品类
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("西餐减150元券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：喜茶免单券（TARGET类型）
    private Coupon initHeeTeaCoupon() {
        if (!couponRepository.existsByTitle("喜茶免单券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("喜茶免单券")
                    .setType(CouponType.TARGET)
                    .setFixedPrice(BigDecimal.ZERO)           // 固定价格0元（免单）
                    .setMaxDiscount(new BigDecimal("20"))     // 最高抵扣20元
                    .setApplicableMerchant(456L)              // 喜茶五角场万达店ID假设为456
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("喜茶免单券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：6折奖励券（DISCOUNT类型）
    private Coupon initSixDiscountCoupon() {
        if (!couponRepository.existsByTitle("6折奖励券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("6折奖励券")
                    .setType(CouponType.DISCOUNT)
                    .setDiscountRate(0.6f)    // 6折
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("6折奖励券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 为用户分配优惠券
    private void assignCouponToUser(Long userId, Long couponId) {
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCouponRepository.save(userCoupon);
    }
}