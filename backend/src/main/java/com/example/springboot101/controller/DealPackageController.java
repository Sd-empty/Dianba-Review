package com.example.springboot101.controller;

import com.example.springboot101.service.DealPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 套餐管理控制器
 * <p>
 * 处理套餐数据查询业务，提供实时销量接口
 * </p>
 *
 * @author YourName
 */
@RestController
@RequestMapping("/deal-packages")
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
    public Response getSales(
            @PathVariable Long id) {
        return new Response(200, "查询成功", dealPackageService.getSales(id).toString());
    }
}