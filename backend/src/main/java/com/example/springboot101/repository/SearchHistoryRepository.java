package com.example.springboot101.repository;

import com.example.springboot101.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    // 根据用户 ID 查找该用户的所有搜索历史记录
    List<SearchHistory> findByUserIdOrderByTimestampDesc(Long userId);

    // 删除用户超出的搜索历史记录（最多 10 条）
    void deleteByUserIdAndIdNotIn(Long userId, List<Long> keepIds);
}

