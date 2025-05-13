package com.example.springboot101.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "coupon_id") // 显式指定列名
    private Long couponId;

    @Column(nullable = false, length = 50)
    private String title;

    @Column(length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CouponType type;

    @Column(precision = 10, scale = 2)
    private BigDecimal threshold; // 使用门槛

    @Column(precision = 10, scale = 2)
    private BigDecimal maxDiscount; // 最大抵扣金额

    // 针对特定优惠券类型的字段
    // 这是针对打折类
    @Column(nullable = true)
    private float discountRate;

    //这是针对秒杀类
    @Column(nullable = true)
    private BigDecimal fixedPrice;//

    @Column(length = 20)
    private String applicableCategory; // 适用品类

    @Column
    private Long applicableMerchant; // 适用商户ID

    @Column
    private LocalDateTime expireTime; // 截止时间

    @Column
    private Integer validHours; // 有效小时数（领取后）

    @Column
    private Integer totalQuota; // 发放总量

    @Column
    private Integer userLimit; // 每人限领

    @Column
    private boolean isForNewUser; // 是否为新用户券

    public Coupon() {
    }

    // 添加静态 builder() 方法
    public static CouponBuilder builder() {
        return new CouponBuilder();
    }

    // 新增静态建造者类
    public static class CouponBuilder {
        private final Coupon coupon = new Coupon();

        // 强制设置必填字段
        public CouponBuilder setTitle(String title) {
            coupon.setTitle(title);
            return this;
        }

        public CouponBuilder setType(CouponType type) {
            coupon.setType(type);
            return this;
        }

        // 可选字段的链式方法
        public CouponBuilder setThreshold(BigDecimal threshold) {
            coupon.setThreshold(threshold);
            return this;
        }

        public CouponBuilder setMaxDiscount(BigDecimal maxDiscount) {
            coupon.setMaxDiscount(maxDiscount);
            return this;
        }

        public CouponBuilder setDiscountRate(float discountRate) {
            coupon.setDiscountRate(discountRate);
            return this;
        }

        public CouponBuilder setFixedPrice(BigDecimal fixedPrice) {
            coupon.setFixedPrice(fixedPrice);
            return this;
        }

        public CouponBuilder setApplicableCategory(String category) {
            coupon.setApplicableCategory(category);
            return this;
        }

        public CouponBuilder setApplicableMerchant(Long merchantId) {
            coupon.setApplicableMerchant(merchantId);
            return this;
        }

        public CouponBuilder setExpireTime(LocalDateTime expireTime) {
            coupon.setExpireTime(expireTime);
            return this;
        }

        public CouponBuilder setValidHours(Integer hours) {
            coupon.setValidHours(hours);
            return this;
        }

        public CouponBuilder setTotalQuota(Integer quota) {
            coupon.setTotalQuota(quota);
            return this;
        }

        public CouponBuilder setUserLimit(Integer limit) {
            coupon.setUserLimit(limit);
            return this;
        }

        public CouponBuilder setDescription(String description) {
            coupon.setDescription(description);
            return this;
        }

        public CouponBuilder setIsForNewUser(boolean isForNewUser) {
            coupon.setIsForNewUser(isForNewUser);
            return this;
        }

        // 构建时校验必填字段
        public Coupon build() {
            if (coupon.getTitle() == null || coupon.getType() == null) {
                throw new IllegalArgumentException("优惠券标题和类型是必填项");
            }
            // 根据类型校验字段
            switch (coupon.getType()) {
                case DISCOUNT:
                    if (coupon.getDiscountRate().equals(0)) {
                        throw new IllegalArgumentException("折扣券必须设置折扣率");
                    }
                    break;
                case TARGET:
                    if (coupon.getFixedPrice() == null) {
                        throw new IllegalArgumentException("固定金额券必须设置目标价格");
                    }
                    break;
                case FIXED:
                    if (coupon.getMaxDiscount() == null) {
                        throw new IllegalArgumentException("满减券必须设置最大抵扣金额");
                    }
                    break;
            }
            return coupon;
        }
    }


    public Long getId() {
        return couponId;
    }

    public void setId(Long id) {
        this.couponId = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public CouponType getType() {
        return type;
    }

    public void setType(CouponType type) {
        this.type = type;
    }

    public BigDecimal getThreshold() {
        return threshold;
    }

    public void setThreshold(BigDecimal threshold) {
        this.threshold = threshold;
    }

    public BigDecimal getMaxDiscount() {
        return maxDiscount;
    }

    public void setMaxDiscount(BigDecimal maxDiscount) {
        this.maxDiscount = maxDiscount;
    }

    public BigDecimal getDiscountRate() {
        return BigDecimal.valueOf(discountRate);
    }

    public void setDiscountRate(float discountRate) {
        this.discountRate = discountRate;
    }

    public BigDecimal getFixedPrice() {
        return fixedPrice;
    }

    public void setFixedPrice(BigDecimal fixedPrice) {
        this.fixedPrice = fixedPrice;
    }

    public String getApplicableCategory() {
        return applicableCategory;
    }

    public void setApplicableCategory(String applicableCategory) {
        this.applicableCategory = applicableCategory;
    }

    public Long getApplicableMerchant() {
        return applicableMerchant;
    }

    public void setApplicableMerchant(Long applicableMerchant) {
        this.applicableMerchant = applicableMerchant;
    }

    public LocalDateTime getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(LocalDateTime expireTime) {
        this.expireTime = expireTime;
    }

    public Integer getValidHours() {
        return validHours;
    }

    public void setValidHours(Integer validHours) {
        this.validHours = validHours;
    }

    public Integer getTotalQuota() {
        return totalQuota;
    }

    public void setTotalQuota(Integer totalQuota) {
        this.totalQuota = totalQuota;
    }

    public Integer getUserLimit() {
        return userLimit;
    }

    public void setUserLimit(Integer userLimit) {
        this.userLimit = userLimit;
    }

    public void setIsForNewUser(boolean isForNewUser) {
        this.isForNewUser = isForNewUser;
    }

    public boolean getIsForNewUser() {
        return isForNewUser;
    }
}