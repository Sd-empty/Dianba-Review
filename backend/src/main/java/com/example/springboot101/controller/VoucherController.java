package com.example.springboot101.controller;

import com.example.springboot101.entity.User;
import com.example.springboot101.entity.Voucher;
import com.example.springboot101.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * 电子券码管理控制器
 * <p>
 * 处理券码生成、查询等业务，包含二维码生成逻辑
 * </p>
 *
 * @author YourName
 */
@RestController
@RequestMapping("/vouchers")
public class VoucherController {

    @Autowired
    private VoucherService voucherService;

    /**
     * 获取订单关联券码
     * <p>
     * 生成16位唯一券码及对应二维码
     * </p>
     *
     * @param user 当前登录用户
     * @param orderId 路径参数中的订单ID
     * @return 包含券码详情的响应对象
     * @throws SecurityException 当订单不属于当前用户时抛出
     */
    @GetMapping("/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public Response getVoucher(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId) {
        Voucher voucher = voucherService.getVoucherByOrder(user.getId(), orderId);
        return new Response(200, "查询成功", voucher.toString());
    }
}