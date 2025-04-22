package com.example.springboot101.repository;

import com.example.springboot101.entity.UserCoupon;
import com.example.springboot101.entity.CouponStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    // 根据用户ID和状态查询优惠券（用于卡包展示）
    List<UserCoupon> findByUserIdAndStatus(Long userId, CouponStatus status);

    // 统计用户对某券的领取数量（用于领取限制校验）
    Long countByUserIdAndCouponId(Long userId, Long couponId);
}