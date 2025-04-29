// ExpirationValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.DealPackage;
import com.example.springboot101.entity.Order;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ExpirationValidator implements CouponValidator {
    @Override
    public void validate(Coupon coupon, DealPackage dealPackage, BigDecimal originalAmount) {
        // 不需要 dealPackage 或金额，保留原有逻辑
        if (coupon.getExpireTime() != null
                && coupon.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("优惠券已过期");
        }
    }
}