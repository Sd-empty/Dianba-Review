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
}

