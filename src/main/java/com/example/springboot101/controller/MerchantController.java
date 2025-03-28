package com.example.springboot101.controller;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 搜索商家
     *
     * @param keyword 搜索关键词（支持名称和类别）
     * @param userId 用户 ID
     * @return 商家列表
     */
    @GetMapping("/search")
    public List<Merchant> searchMerchants(@RequestParam String keyword, @RequestParam Long userId,@RequestParam(defaultValue = "default") String sortBy ) {
        // 保存搜索历史
        merchantService.saveSearchHistory(keyword, userId);

        // 搜索商家
        return merchantService.searchMerchants(keyword,sortBy);
    }

    /**
     * 商家筛选接口
     *
     * @param minRating    最小评分
     * @param maxRating    最大评分
     * @param minPrice     最低价格
     * @param maxPrice     最高价格
     * @param minAverageCost 最低人均消费
     * @param maxAverageCost 最高人均消费
     * @return 筛选后的商家列表
     */
    @GetMapping("/filter")
    public List<Merchant> filterMerchants(
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Double maxRating,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) Double minAverageCost,
            @RequestParam(required = false) Double maxAverageCost) {
        return merchantService.filterMerchants(minRating, maxRating, minPrice, maxPrice, minAverageCost, maxAverageCost);
    }
}

