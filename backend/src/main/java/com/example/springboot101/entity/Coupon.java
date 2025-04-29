package com.example.springboot101.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "coupons")
public class Coupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    @Column(nullable = false)
    private float discountRate;

    //这是针对秒杀类
    @Column(nullable = false)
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

    public Coupon() {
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

}