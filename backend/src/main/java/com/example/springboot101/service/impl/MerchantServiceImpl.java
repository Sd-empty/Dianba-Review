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
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

@Service
public class MerchantServiceImpl implements MerchantService {

    private static final int MAX_SEARCH_HISTORY_SIZE = 10; // 最大保存搜索历史的条数
    private static final List<String> VALID_SORT_OPTIONS = List.of("rating", "averagecost", "default");

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private SearchHistoryRepository searchHistoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public List<Merchant> searchMerchants(@NonNull String keyword, @NonNull String sortBy) {
        // 参数校验
        if (!StringUtils.hasText(keyword)) {
            throw new IllegalArgumentException("搜索关键词不能为空");
        }

        // 验证排序方式是否合法
        if (!VALID_SORT_OPTIONS.contains(sortBy.toLowerCase())) {
            throw new IllegalArgumentException("无效的排序方式: " + sortBy + "，支持的排序方式包括: " + String.join(", ", VALID_SORT_OPTIONS));
        }

        // 使用关键词模糊查询商家的名称或类别
        List<Merchant> merchants = merchantRepository.findByNameContainingOrCategoryContaining(keyword);

        if (merchants.isEmpty()) {
            return Collections.emptyList(); // 返回空集合而非null
        }

        //根据sortBy确定排序方式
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
                    // 防止除零错误
                    double costFactor1 = m1.getAverageCost() <= 0 ? 0 : 1 / m1.getAverageCost();
                    double costFactor2 = m2.getAverageCost() <= 0 ? 0 : 1 / m2.getAverageCost();
                    double score1 = m1.getRating() * 0.7 + costFactor1 * 0.3;
                    double score2 = m2.getRating() * 0.7 + costFactor2 * 0.3;
                    return Double.compare(score2, score1);
                });
        }
        return merchants;
    }

    @Override
    public void saveSearchHistory(@NonNull String keyword, @NonNull Long userId) {
        if (!StringUtils.hasText(keyword)) {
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
    public List<Merchant> filterMerchants(
            @Nullable Double minRating, @Nullable Double maxRating,
            @Nullable Double minPrice, @Nullable Double maxPrice,
            @Nullable Double minAverageCost, @Nullable Double maxAverageCost) {

        // 参数校验
        if (minRating != null && maxRating != null && minRating > maxRating) {
            throw new IllegalArgumentException("最小评分不能大于最大评分");
        }

        if (minPrice != null && maxPrice != null && minPrice > maxPrice) {
            throw new IllegalArgumentException("最小价格不能大于最大价格");
        }

        if (minAverageCost != null && maxAverageCost != null && minAverageCost > maxAverageCost) {
            throw new IllegalArgumentException("最小人均消费不能大于最大人均消费");
        }

        // 检查评分范围
        if ((minRating != null && (minRating < 0 || minRating > 5)) ||
                (maxRating != null && (maxRating < 0 || maxRating > 5))) {
            throw new IllegalArgumentException("评分范围应在0-5之间");
        }

        // 检查价格范围
        if ((minPrice != null && minPrice < 0) || (maxPrice != null && maxPrice < 0) ||
                (minAverageCost != null && minAverageCost < 0) || (maxAverageCost != null && maxAverageCost < 0)) {
            throw new IllegalArgumentException("输入不能为负数");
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

        // 使用Specification执行查询并返回空集合而非null
        List<Merchant> results = merchantRepository.findAll(spec);
        return results != null ? results : Collections.emptyList();
    }
}

