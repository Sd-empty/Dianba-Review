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
    @Query("SELECT uc FROM UserCoupon uc WHERE uc.userId = ?1 AND uc.status = 'UNUSED' AND (uc.expireTime IS NULL OR uc.expireTime > CURRENT_TIMESTAMP)")
    List<UserCoupon> findAvailableCoupons(Long userId);

    /**
     * 查询用户所有优惠券（包括已使用和已过期的）
     * @param userId 用户ID
     * @return 用户的所有优惠券
     */
    List<UserCoupon> findByUserId(Long userId);

    /**
     * 标记优惠券为已使用
     * @param couponId 用户券关系ID
     */
    @Modifying
    @Query("UPDATE UserCoupon uc SET uc.status = 'USED' WHERE uc.id = ?1")
    void markAsUsed(Long couponId);

    /**
     * 统计优惠券发放数量
     * @param id 优惠券ID
     * @return 已发放数量
     */
    Integer countByCouponId(Long id);

    /**
     * 统计用户领取某张优惠券的数量
     * @param userId 用户ID
     * @param couponId 优惠券ID
     * @return 用户已领取数量
     */
    Integer countByUserIdAndCouponId(Long userId, Long couponId);

    List<UserCoupon> findByUserIdAndCouponIdIn(Long userId, List<Long> couponIds);

    long countByUserIdAndCouponIdIn(Long userId, List<Long> couponIds); // 用于检查用户是否已领取某类奖励券
}