package com.example.springboot101.service.impl;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.entity.SearchHistory;
import com.example.springboot101.entity.User;
import com.example.springboot101.exception.UserNotFoundException;
import com.example.springboot101.repository.MerchantRepository;
import com.example.springboot101.repository.UserRepository;
import com.example.springboot101.repository.SearchHistoryRepository;
import com.example.springboot101.repository.specification.MerchantSpecification;
import com.example.springboot101.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MerchantServiceImpl implements MerchantService {

    private static final int MAX_SEARCH_HISTORY_SIZE = 10; // 最大保存搜索历史的条数

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Merchant> searchMerchants(String keyword,String sortBy) {
        // 参数校验
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("搜索关键词不能为空");
        }

        // 验证排序方式是否合法
        List<String> validSortOptions = List.of("rating", "averagecost", "default");
        if (!validSortOptions.contains(sortBy.toLowerCase())) {
            throw new IllegalArgumentException("无效的排序方式: " + sortBy + "，支持的排序方式包括: " + String.join(", ", validSortOptions));
        }

        // 使用关键词模糊查询商家的名称或类别
        List<Merchant> merchants = merchantRepository.findByNameContainingOrCategoryContaining(keyword);

        //利用关键词sortBy来确定使用哪一种排序方式
        switch (sortBy.toLowerCase()) {
            case "rating":
                merchants.sort((m1, m2) -> Double.compare(m2.getRating(), m1.getRating()));
                break;
            case "averagecost":
                merchants.sort((m1, m2) -> Double.compare(m1.getAverageCost(), m2.getAverageCost()));
                break;
            case "default":
            default:
                // 综合排序逻辑（评分权重 70%，消费价格取倒数，权重 30%）
                merchants.sort((m1, m2) -> {
                    double score1 = m1.getRating() * 0.7 + (1 / m1.getAverageCost()) * 0.3;
                    double score2 = m2.getRating() * 0.7 + (1 / m2.getAverageCost()) * 0.3;
                    return Double.compare(score2, score1);
                });
        }
        return merchants;
    }

    @Override
    public void saveSearchHistory(String keyword, Long userId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException("搜索关键词不能为空");
        }

        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID无效");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("无法找到ID为" + userId + "的用户"));

        // 创建新的搜索历史记录
        SearchHistory history = new SearchHistory();
        history.setUser(user);
        history.setKeyword(keyword);
        history.setTimestamp(System.currentTimeMillis());
        searchHistoryRepository.save(history);

        // 获取该用户的所有搜索历史
        List<SearchHistory> userHistory = searchHistoryRepository.findByUserIdOrderByTimestampDesc(userId);

        // 如果历史记录超过最大限制，删除最旧的记录
        if (userHistory.size() > MAX_SEARCH_HISTORY_SIZE) {
            List<Long> keepIds = userHistory.subList(0, MAX_SEARCH_HISTORY_SIZE).stream()
                    .map(SearchHistory::getId)
                    .toList();
            searchHistoryRepository.deleteByUserIdAndIdNotIn(userId, keepIds);
        }
    }

    @Override
    public List<Merchant> filterMerchants(Double minRating, Double maxRating,
                                          Double minPrice, Double maxPrice,
                                          Double minAverageCost, Double maxAverageCost) {
        // 评分范围校验 (0-5)
        if (minRating != null && (minRating < 0 || minRating > 5)) {
            throw new IllegalArgumentException("最小评分必须在0到5之间");
        }
        if (maxRating != null && (maxRating < 0 || maxRating > 5)) {
            throw new IllegalArgumentException("最大评分必须在0到5之间");
        }
        if (minRating != null && maxRating != null && minRating > maxRating) {
            throw new IllegalArgumentException("最小评分不能大于最大评分");
        }

        // 价格范围校验
        if (minPrice != null && minPrice < 0) {
            throw new IllegalArgumentException("最低价格不能为负数");
        }
        if (maxPrice != null && maxPrice < 0) {
            throw new IllegalArgumentException("最高价格不能为负数");
        }
        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("最低价格不能高于最高价格");
        }

        // 人均消费范围校验
        if (minAverageCost != null && minAverageCost < 0) {
            throw new IllegalArgumentException("最低人均消费不能为负数");
        }
        if (maxAverageCost != null && maxAverageCost < 0) {
            throw new IllegalArgumentException("最高人均消费不能为负数");
        }
        if (minAverageCost != null && maxAverageCost != null && minAverageCost > maxAverageCost) {
            throw new IllegalArgumentException("最低人均消费不能高于最高人均消费");
        }

        // 动态构建Specification
        Specification<Merchant> spec = Specification.where(null);

        // 根据传入的筛选条件构建Specification
        if (minRating != null) {
            spec = spec.and(MerchantSpecification.ratingGreaterThanEqual(minRating));
        }
        if (maxRating != null) {
            spec = spec.and(MerchantSpecification.ratingLessThanEqual(maxRating));
        }
        if (minPrice != null) {
            spec = spec.and(MerchantSpecification.priceGreaterThanEqual(minPrice));
        }
        if (maxPrice != null) {
            spec = spec.and(MerchantSpecification.priceLessThanEqual(maxPrice));
        }
        if (minAverageCost != null) {
            spec = spec.and(MerchantSpecification.averageCostGreaterThanEqual(minAverageCost));
        }
        if (maxAverageCost != null) {
            spec = spec.and(MerchantSpecification.averageCostLessThanEqual(maxAverageCost));
        }

        // 使用Specification执行查询
        return merchantRepository.findAll(spec);
    }

}

