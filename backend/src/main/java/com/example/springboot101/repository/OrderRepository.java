package com.example.springboot101.repository;

import com.example.springboot101.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 根据用户ID查询订单列表
     * @param userId 用户ID
     * @return 用户历史订单列表（按时间倒序）
     */
    List<Order> findByUserIdOrderByCreateTimeDesc(Long userId);

    // 新增：检查用户是否存在历史订单
    boolean existsByUserId(Long userId);
}