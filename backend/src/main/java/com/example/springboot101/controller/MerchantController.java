package com.example.springboot101.controller;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.service.MerchantService;
import com.example.springboot101.common.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import java.util.List;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {
    @Autowired
    private MerchantService merchantService;

    /**
     * 获取所有商家列表
     */
    @GetMapping
    public ResponseEntity<?> getAllMerchants() {
        try {
            List<Merchant> merchants = merchantService.getAllMerchants();
            return ResponseEntity.ok(new ApiResponse(200, "success", merchants));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(500, "获取商家列表失败: " + e.getMessage(), null));
        }
    }

    /**
     * 搜索商家
     */
    @GetMapping("/search")
    public ResponseEntity<?> searchMerchants(
            @RequestParam String keyword,
            @RequestParam Long userId,
            @RequestParam(defaultValue = "default") String sortBy) {
        try {
            merchantService.saveSearchHistory(keyword, userId);
            List<Merchant> merchants = merchantService.searchMerchants(keyword, sortBy);
            return ResponseEntity.ok(new ApiResponse(200, "success", merchants));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(500, "搜索商家失败: " + e.getMessage(), null));
        }
    }

    /**
     * 商家筛选接口
     */
    @GetMapping("/filter")
    public ResponseEntity<?> filterMerchants(
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxRating,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minAverageCost,
            @RequestParam(required = false) Double maxAverageCost) {
        try {
            List<Merchant> merchants = merchantService.filterMerchants(
                minRating, maxRating, minPrice, maxPrice, minAverageCost, maxAverageCost);
            return ResponseEntity.ok(new ApiResponse(200, "success", merchants));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(500, "筛选商家失败: " + e.getMessage(), null));
        }
    }

    /**
     * 获取单个商家详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getMerchantById(@PathVariable Long id) {
        try {
            Merchant merchant = merchantService.getMerchantById(id);
            if (merchant == null) {
                return ResponseEntity.status(404)
                    .body(new ApiResponse(404, "商家不存在", null));
            }
            return ResponseEntity.ok(new ApiResponse(200, "success", merchant));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(new ApiResponse(500, "获取商家详情失败: " + e.getMessage(), null));
        }
    }
}
