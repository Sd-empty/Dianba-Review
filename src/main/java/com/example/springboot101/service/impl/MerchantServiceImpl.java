package com.example.springboot101.service.impl;

import com.example.springboot101.entity.Merchant;
import com.example.springboot101.entity.SearchHistory;
import com.example.springboot101.entity.User;
import com.example.springboot101.repository.MerchantRepository;
import com.example.springboot101.repository.UserRepository;
import com.example.springboot101.repository.SearchHistoryRepository;
import com.example.springboot101.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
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
    public List<Merchant> searchMerchants(String keyword) {
        // 使用关键词模糊查询商家的名称或类别
        return merchantRepository.findByNameContainingOrCategoryContaining(keyword);
    }

    @Override
    public void saveSearchHistory(String keyword, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 创建新的搜索历史记录
        SearchHistory history = new SearchHistory();
        history.setUser(user); // 假设已经有一个 User 实体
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
}

