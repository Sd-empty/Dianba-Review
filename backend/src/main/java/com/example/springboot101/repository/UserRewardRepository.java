package com.example.springboot101.repository;

import com.example.springboot101.entity.UserReward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRewardRepository extends JpaRepository<UserReward, Long> {
    // 检查用户是否已获得指定类型奖励
    boolean existsByUserIdAndRewardType(Long userId, String rewardType);
}