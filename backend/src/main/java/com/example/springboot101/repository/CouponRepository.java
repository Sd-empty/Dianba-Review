package com.example.springboot101.repository;

import com.example.springboot101.entity.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    // 可根据标题查询优惠券模板（用于新人券发放）
    Coupon findByTitle(String title);
}