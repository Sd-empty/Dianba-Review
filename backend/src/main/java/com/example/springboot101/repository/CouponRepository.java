package com.example.springboot101.repository;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.CouponType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    /**
     * 根据类型查询优惠券模板
     * @param type 优惠券类型
     * @return 对应类型的可用优惠券列表
     */
    List<Coupon> findByType(CouponType type);

    /**
     * 查询新人专享券
     * @param isForNewUser 是否为新人券
     * @return 新人专享券列表
     */
    List<Coupon> findByIsForNewUser(boolean isForNewUser);

    // 根据标题判断是否存在
    boolean existsByTitle(String title);

    // 根据标题查询（标题唯一）
    Optional<Coupon> findByTitle(String title);
}