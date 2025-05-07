package com.example.springboot101.controller;

import com.example.springboot101.entity.User;
import com.example.springboot101.entity.CouponType;
import com.example.springboot101.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 优惠券管理控制器
 * <p>
 * 处理优惠券领取、查询等业务，包含新人券发放逻辑
 * </p>
 *
 * @author YourName
 */
@RestController
@RequestMapping("/coupons")
public class CouponController {

    @Autowired
    private CouponService couponService;

    /**
     * 领取新人优惠券接口
     * <p>
     * 校验用户首单状态并发放指定类型优惠券
     * </p>
     *
     * @param user 当前登录用户
     * @param type 优惠券类型参数
     * @return 操作结果响应
     * @throws IllegalStateException 当用户不满足领取条件时抛出
     */
    @PostMapping("/claim")
    @PreAuthorize("isAuthenticated()")
    public Response claimCoupon(
            @AuthenticationPrincipal User user,
            @RequestParam CouponType type) {
        couponService.claimNewUserCoupon(user, type);
        return new Response(200, "领取成功");
    }

    /**
     * 查询用户卡包接口
     * <p>
     * 返回用户持有的所有优惠券及其状态
     * </p>
     *
     * @param user 当前登录用户
     * @return 包含优惠券列表的响应对象
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public Response getMyCoupons(
            @AuthenticationPrincipal User user) {
        return new Response(200, "查询成功", couponService.getUserCoupons(user.getId()).toString());
    }
}