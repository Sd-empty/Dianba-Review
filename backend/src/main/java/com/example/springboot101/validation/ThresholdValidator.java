// ThresholdValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.Order;

public class ThresholdValidator implements CouponValidator {
    @Override
    public void validate(Coupon coupon, Order order) {
        if (coupon.getThreshold() != null &&
                order.getAmount().compareTo(coupon.getThreshold()) < 0) {
            throw new IllegalArgumentException("未达到使用门槛");
        }
    }
}