// DiscountStrategy.java
package com.example.springboot101.strategy;

import com.example.springboot101.entity.Coupon;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component // 新增注解
public class DiscountStrategy implements CouponStrategy {
    @Override
    public BigDecimal calculate(BigDecimal originalAmount, Coupon coupon) {
        // 折扣逻辑：订单金额 * 折扣率（如0.9表示9折）
        BigDecimal discounted = originalAmount.multiply(coupon.getDiscountRate());

        // 应用最大抵扣金额限制
        if (coupon.getMaxDiscount() != null) {
            BigDecimal maxDiscount = coupon.getMaxDiscount();
            BigDecimal actualDiscount = originalAmount.subtract(discounted);
            if (actualDiscount.compareTo(maxDiscount) > 0) {
                return originalAmount.subtract(maxDiscount);
            }
        }
        return discounted;
    }
}