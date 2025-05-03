// ThresholdValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.DealPackage;
import com.example.springboot101.entity.Order;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
@Component  // 关键：必须添加 @Component
public class ThresholdValidator implements CouponValidator {
    @Override
    public void validate(Coupon coupon, DealPackage dealPackage, BigDecimal originalAmount) {
        // 使用原始金额校验门槛
        if (coupon.getThreshold() != null
                && originalAmount.compareTo(coupon.getThreshold()) < 0) {
            throw new IllegalArgumentException("未达到使用门槛");
        }
    }
}