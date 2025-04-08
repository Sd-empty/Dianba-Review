package com.example.springboot101.controller;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商家控制器
 * <p>
 * 该控制器提供商家相关的API接口，包括搜索商家和商家筛选功能。
 * </p>
 *
 * @author Xu&Zou
 */
@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * 搜索商家
     * <p>
     * 根据关键词搜索商家，并保存用户的搜索历史。支持按名称和类别进行搜索，
     * 并可通过sortBy参数指定排序方式。
     * </p>
     *
     * @param keyword 搜索关键词（支持名称和类别）
     * @param userId 用户ID，用于记录搜索历史
     * @param sortBy 排序方式，默认为"default"
     * @return 符合搜索条件的商家列表
     */
    @GetMapping("/search")
    public List<Merchant> searchMerchants(@RequestParam String keyword, @RequestParam Long userId, @RequestParam(defaultValue = "default") String sortBy) {
        // 保存搜索历史
        merchantService.saveSearchHistory(keyword, userId);

        // 搜索商家
        return merchantService.searchMerchants(keyword, sortBy);
    }

    /**
     * 商家筛选接口
     * <p>
     * 根据多种条件筛选商家，包括评分范围、价格范围和人均消费范围。
     * 所有参数都是可选的，未提供的参数将不作为筛选条件。
     * </p>
     *
     * @param minRating 最小评分
     * @param maxRating 最大评分
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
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
