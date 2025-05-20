package com.example.springboot101.repository;

import com.example.springboot101.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // 查找商户的所有顶级评论（非回复）
    List<Review> findByMerchantIdAndParentIdIsNullOrderByCreatedAtDesc(Long merchantId);

    // 查找某条评论的所有回复
    List<Review> findByParentIdOrderByCreatedAtAsc(Long parentId);

    // 查找用户的所有有效点评（顶级评论且内容超过15个字）
    @Query("SELECT r FROM Review r WHERE r.userId = ?1 AND r.parentId IS NULL AND LENGTH(r.content) >= 15")
    List<Review> findEffectiveReviewsByUserId(Long userId);

    // 根据商户ID和用户ID查询
    List<Review> findByMerchantIdAndUserIdOrderByCreatedAtDesc(Long merchantId, Long userId);

    // 查询某用户的所有评论数量
    long countByUserId(Long userId);

    // 查询某用户的有效点评数量（顶级评论且内容超过15个字）
    @Query("SELECT COUNT(r) FROM Review r WHERE r.userId = ?1 AND r.parentId IS NULL AND LENGTH(r.content) >= 15")
    long countEffectiveReviewsByUserId(Long userId);
}