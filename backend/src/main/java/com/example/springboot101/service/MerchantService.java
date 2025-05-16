package com.example.springboot101.service;

import com.example.springboot101.entity.Merchant;
import java.util.List;

public interface MerchantService {
    // 基础方法
    List<Merchant> getAllMerchants();
    Merchant getMerchantById(Long id);
    
    // 搜索相关方法
    List<Merchant> searchMerchants(String keyword, String sortBy);
    void saveSearchHistory(String keyword, Long userId);
    
    // 筛选方法
    List<Merchant> filterMerchants(Double minRating, Double maxRating,
                                 Double minPrice, Double maxPrice,
                                 Double minAverageCost, Double maxAverageCost);
}

