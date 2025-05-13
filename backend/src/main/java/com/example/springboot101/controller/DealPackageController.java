package com.example.springboot101.controller;

import com.example.springboot101.entity.DealPackage;
import com.example.springboot101.service.DealPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;

/**
 * 套餐管理控制器
 * <p>
 * 处理套餐数据查询业务，提供实时销量接口
 * </p>
 *
 * @author YourName
 */
@RestController
@RequestMapping("/api/deal-packages")
public class DealPackageController {

    @Autowired
    private DealPackageService dealPackageService;

    /**
     * 获取套餐实时销量
     * <p>
     * 供前端页面动态刷新销量显示
     * </p>
     *
     * @param id 路径参数中的套餐ID
     * @return 包含销量数值的响应对象
     */
    @GetMapping("/{id}/sales")
    public ResponseEntity<?> getSales(
            @PathVariable Long id) {
        try {
            Integer sales = dealPackageService.getSales(id);
            return ResponseEntity.ok(new Response(200, "查询成功", sales.toString()));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new Response(500, "获取销量失败: " + e.getMessage(), null));
        }
    }
    
    /**
     * 获取商家的所有团购套餐
     * <p>
     * 根据商家ID查询其所有团购套餐
     * </p>
     *
     * @param merchantId 商家ID
     * @return 包含套餐列表的响应对象
     */
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<?> getDealPackagesByMerchantId(
            @PathVariable Long merchantId) {
        try {
            List<DealPackage> dealPackages = dealPackageService.getDealPackagesByMerchantId(merchantId);
            return ResponseEntity.ok(new Response(200, "查询成功", dealPackages));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new Response(500, "获取套餐列表失败: " + e.getMessage(), null));
        }
    }
}