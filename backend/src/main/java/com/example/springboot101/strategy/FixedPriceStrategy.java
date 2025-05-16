// FixedPriceStrategy.java
package com.example.springboot101.strategy;

import com.example.springboot101.entity.Coupon;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component // 新增注解
public class FixedPriceStrategy implements CouponStrategy {
    @Override
    public BigDecimal calculate(BigDecimal originalAmount, Coupon coupon) {
        // 秒杀券逻辑：价格≤20元直接降为0.01元，价格>20元减20元
        BigDecimal threshold = new BigDecimal("20");
        if (originalAmount.compareTo(threshold) <= 0) {
            return new BigDecimal("0.01");
        } else {
            BigDecimal result = originalAmount.subtract(threshold);
            // 保证最低为0.01元
            return result.compareTo(new BigDecimal("0.01")) < 0 ? new BigDecimal("0.01") : result;
        }
    }
}