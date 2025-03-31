package com.example.springboot101.service;

import com.example.springboot101.entity.Merchant;

import java.util.List;

public interface MerchantService {

    /**
     * 根据关键词搜索商家（支持模糊搜索名称和类别）
     *
     * @param keyword 搜索关键词
     * @return 商家列表
     */
    List<Merchant> searchMerchants(String keyword,String sortBy);

    /**
     * 保存搜索历史记录
     *
     * @param keyword 搜索关键词
     * @param userId  用户 ID
     */
    void saveSearchHistory(String keyword, Long userId);

    /**
     * 根据筛选条件进行筛选
     *
     * @param minRating    最小评分
     * @param maxRating    最大评分
     * @param minPrice     最低价格
     * @param maxPrice     最高价格
     * @param minAverageCost 最低人均消费
     * @param maxAverageCost 最高人均消费
     * @return 筛选后的商家列表
     */
    List<Merchant> filterMerchants(Double minRating, Double maxRating,
                                   Double minPrice, Double maxPrice,
                                   Double minAverageCost, Double maxAverageCost);
}

