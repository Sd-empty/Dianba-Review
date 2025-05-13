package com.example.springboot101.controller;

import com.example.springboot101.entity.Order;
import com.example.springboot101.entity.User;
import com.example.springboot101.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 订单管理控制器
 * <p>
 * 负责处理订单创建、查询等核心业务，包含严格的权限控制和数据校验逻辑
 * </p>
 *
 * @author YourName
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 创建新订单接口
     * <p>
     * 接收用户选择的套餐和优惠券信息，完成订单创建流程
     * </p>
     *
     * @param user 通过Spring Security注入的已认证用户
     * @param request 包含套餐ID和优惠券ID的请求体
     * @return 包含操作结果的响应对象
     * @apiNote 需要用户登录状态，系统会自动校验套餐有效性
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response createOrder(
            @AuthenticationPrincipal User user,
            @RequestBody OrderRequest request) {
        Order order = orderService.createOrder(
                user.getId(),
                request.getDealPackageId(),
                request.getCouponId()
        );
        return new Response(200, "订单创建成功", order.getId());
    }

    /**
     * 获取订单详情接口
     * <p>
     * 根据订单ID查询详细信息，严格校验订单归属
     * </p>
     *
     * @param user 当前登录用户
     * @param id 路径参数中的订单ID
     * @return 包含订单详情的响应对象
     * @throws SecurityException 当订单不属于当前用户时抛出
     */
    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Response getOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        Order order = orderService.getOrder(user.getId(), id);
        return new Response(200, "查询成功", order.toString());
    }

    /**
     * 获取当前用户所有订单及详细信息
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public Response getMyOrders(@AuthenticationPrincipal User user) {
        // 这里建议返回 List<OrderDetailVO>，包含订单、套餐、商家、券码等信息
        List<OrderDetailVO> orders = orderService.getMyOrders(user.getId());
        return new Response(200, "查询成功", orders);
    }

    /**
     * 订单请求参数载体
     * <p>
     * 隔离实体与接口参数，增强接口安全性
     * </p>
     */
    static class OrderRequest {
        /** 关联的套餐ID */
        private Long dealPackageId;

        /** 可选使用的优惠券ID */
        private Long couponId;

        // Getter & Setter
        public Long getDealPackageId() { return dealPackageId; }
        public void setDealPackageId(Long dealPackageId) { this.dealPackageId = dealPackageId; }
        public Long getCouponId() { return couponId; }
        public void setCouponId(Long couponId) { this.couponId = couponId; }
    }
}