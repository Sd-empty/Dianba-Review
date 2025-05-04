// CouponStrategy.java
package com.example.springboot101.strategy;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.Order;
import java.math.BigDecimal;

public interface CouponStrategy {
    /**
     * 计算优惠后的订单金额
     * @param originalAmount 原订单金额
     * @param coupon 使用的优惠券
     * @return 实际支付金额
     */
    BigDecimal calculate(BigDecimal originalAmount, Coupon coupon);
}