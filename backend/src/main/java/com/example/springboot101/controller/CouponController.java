package com.example.springboot101.controller;

import com.example.springboot101.entity.User;
import com.example.springboot101.entity.CouponType;
import com.example.springboot101.entity.Coupon;
import com.example.springboot101.service.CouponService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
/**
 * 优惠券管理控制器
 * <p>
 * 处理优惠券领取、查询等业务，包含新人券发放逻辑
 * </p>
 *
 * @author YourName
 */
@RestController
@RequestMapping("/api/coupons")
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
        if (user == null) {
            return new Response(401, "用户未登录");
        }
        return new Response(200, "查询成功", couponService.getUserCoupons(user.getId()));
    }

    /**
     * 获取可用的新人优惠券列表
     * <p>
     * 返回系统中所有可供新用户领取的优惠券模板
     * </p>
     *
     * @return 包含优惠券模板列表的响应对象
     */
    @GetMapping("/available")
    @PreAuthorize("isAuthenticated()")
    public Response getAvailableCoupons(@AuthenticationPrincipal User user) {
        if (user == null) {
            return new Response(401, "用户未登录");
        }
        List<Map<String, Object>> availableCoupons = couponService.getAvailableNewUserCoupons(user.getId());
        return new Response(200, "查询成功", availableCoupons);
    }

    /**
     * 新增：按券ID领取新人券
     */
    @PostMapping("/claimById")
    @PreAuthorize("isAuthenticated()")
    public Response claimCouponById(
            @AuthenticationPrincipal User user,
            @RequestParam Long couponId) {
        couponService.claimNewUserCouponById(user, couponId);
        return new Response(200, "领取成功");
    }
}