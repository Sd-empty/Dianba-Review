// FixedPriceStrategy.java
package com.example.springboot101.strategy;

import com.example.springboot101.entity.Coupon;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component // 新增注解
public class FixedPriceStrategy implements CouponStrategy {
    @Override
    public BigDecimal calculate(BigDecimal originalAmount, Coupon coupon) {
        // 固定价格逻辑：直接设置为指定金额
        BigDecimal fixedPrice = coupon.getFixedPrice();
        return fixedPrice.compareTo(originalAmount) < 0 ?
                fixedPrice : originalAmount;
    }
}