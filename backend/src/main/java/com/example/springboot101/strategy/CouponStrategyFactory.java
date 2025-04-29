// CouponStrategyFactory.java
package com.example.springboot101.strategy;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.CouponType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class CouponStrategyFactory {
    private final Map<CouponType, CouponStrategy> strategies = new EnumMap<>(CouponType.class);

    // 通过构造器注入所有策略 Bean
    @Autowired
    public CouponStrategyFactory(
            DiscountStrategy discountStrategy,
            FixedAmountStrategy fixedAmountStrategy,
            FixedPriceStrategy fixedPriceStrategy
    ) {
        strategies.put(CouponType.DISCOUNT, discountStrategy);
        strategies.put(CouponType.FIXED, fixedAmountStrategy);
        strategies.put(CouponType.TARGET, fixedPriceStrategy);
    }

    public CouponStrategy getStrategy(Coupon coupon) {
        CouponType type = coupon.getType();
        if (!strategies.containsKey(type)) {
            throw new IllegalArgumentException("Unsupported coupon type: " + type);
        }
        return strategies.get(type);
    }
}