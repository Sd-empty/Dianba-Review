package com.example.springboot101.service;

import com.example.springboot101.entity.Merchant;

import java.util.List;

/**
 * 商家服务接口，提供商家相关的业务功能
 *
 * @author YourName
 * @version 1.0
 * @since 1.0
 */
public interface MerchantService {

    /**
     * 根据关键词搜索商家（支持模糊搜索名称和类别）
     *
     * @param keyword 搜索关键词
     * @param sortBy 排序方式，支持"rating"(按评分)、"price"(按价格)等
     * @return 符合条件的商家列表
     * @throws IllegalArgumentException 当排序参数不合法时抛出
     */
    List<Merchant> searchMerchants(String keyword, String sortBy);

    /**
     * 保存搜索历史记录
     *
     * @param keyword 搜索关键词
     * @param userId 用户ID
     * @throws IllegalArgumentException 当用户ID为空时抛出
     */
    void saveSearchHistory(String keyword, Long userId);

    /**
     * 根据筛选条件进行筛选
     *
     * @param minRating 最小评分，范围0-5
     * @param maxRating 最大评分，范围0-5
     * @param minPrice 最低价格，单位元
     * @param maxPrice 最高价格，单位元
     * @param minAverageCost 最低人均消费，单位元
     * @param maxAverageCost 最高人均消费，单位元
     * @return 符合筛选条件的商家列表
     * @throws IllegalArgumentException 当筛选参数不合法时抛出
     */
    List<Merchant> filterMerchants(Double minRating, Double maxRating,
                                   Double minPrice, Double maxPrice,
                                   Double minAverageCost, Double maxAverageCost);
}

