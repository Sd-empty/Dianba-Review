// FixedAmountStrategy.java
package com.example.springboot101.strategy;

import com.example.springboot101.entity.Coupon;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component // 新增注解
public class FixedAmountStrategy implements CouponStrategy {
    @Override
    public BigDecimal calculate(BigDecimal originalAmount, Coupon coupon) {
        // 满减逻辑：订单金额 >= 门槛金额时，减去优惠金额
        if (originalAmount.compareTo(coupon.getThreshold()) >= 0) {
            BigDecimal discount = coupon.getMaxDiscount();
            return originalAmount.subtract(discount).max(BigDecimal.ZERO);
        }
        return originalAmount;
    }
}