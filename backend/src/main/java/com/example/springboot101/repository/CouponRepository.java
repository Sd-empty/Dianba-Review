package com.example.springboot101.repository;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.CouponType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {

    /**
     * 根据类型查询优惠券模板
     * @param type 优惠券类型
     * @return 对应类型的可用优惠券列表
     */
    List<Coupon> findByType(CouponType type);
}