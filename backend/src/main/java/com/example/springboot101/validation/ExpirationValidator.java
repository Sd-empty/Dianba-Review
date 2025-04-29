// ExpirationValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.Order;
import java.time.LocalDateTime;

public class ExpirationValidator implements CouponValidator {
    @Override
    public void validate(Coupon coupon, Order order) {
        if (coupon.getExpireTime() != null &&
                coupon.getExpireTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("优惠券已过期");
        }
    }
}