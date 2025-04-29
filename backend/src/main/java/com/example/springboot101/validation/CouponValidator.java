// CouponValidator.java
package com.example.springboot101.validation;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.Order;

public interface CouponValidator {
    /**
     * 校验优惠券是否可用
     * @param coupon 优惠券
     * @param order 订单
     * @throws IllegalArgumentException 校验失败时抛出
     */
    void validate(Coupon coupon, Order order);
}