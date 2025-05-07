package com.example.springboot101.repository;

import com.example.springboot101.entity.UserCoupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserCouponRepository extends JpaRepository<UserCoupon, Long> {

    /**
     * 查询用户可用优惠券
     * @param userId 用户ID
     * @return 未使用且未过期的优惠券列表
     */
    @Query("SELECT uc FROM UserCoupon uc WHERE uc.id = ?1 AND uc.status = 'UNUSED' AND (uc.expireTime IS NULL OR uc.expireTime > CURRENT_TIMESTAMP)")
    List<UserCoupon> findAvailableCoupons(Long userId);

    /**
     * 标记优惠券为已使用
     * @param couponId 用户券关系ID
     */
    @Modifying
    @Query("UPDATE UserCoupon uc SET uc.status = 'USED' WHERE uc.id = ?1")
    void markAsUsed(Long couponId);

    Integer countByCouponId(Long id);
}