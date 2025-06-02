package com.example.springboot101.dto;

import com.example.springboot101.entity.CouponType;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CouponDto {
    private Long id;
    private String title;
    private String description;
    private CouponType type;
    private BigDecimal threshold;
    private BigDecimal maxDiscount;
    private BigDecimal discountRate;
    private BigDecimal fixedPrice;
    private String applicableCategory;
    private Long applicableMerchant;
    private LocalDateTime expireTime;
    private Integer validHours;
    private boolean isForNewUser;
    private LocalDateTime claimTime;
    private String status;

    // 构造函数
    public CouponDto() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public CouponType getType() { return type; }
    public void setType(CouponType type) { this.type = type; }

    public BigDecimal getThreshold() { return threshold; }
    public void setThreshold(BigDecimal threshold) { this.threshold = threshold; }

    public BigDecimal getMaxDiscount() { return maxDiscount; }
    public void setMaxDiscount(BigDecimal maxDiscount) { this.maxDiscount = maxDiscount; }

    public BigDecimal getDiscountRate() { return discountRate; }
    public void setDiscountRate(BigDecimal discountRate) { this.discountRate = discountRate; }

    public BigDecimal getFixedPrice() { return fixedPrice; }
    public void setFixedPrice(BigDecimal fixedPrice) { this.fixedPrice = fixedPrice; }

    public String getApplicableCategory() { return applicableCategory; }
    public void setApplicableCategory(String applicableCategory) { this.applicableCategory = applicableCategory; }

    public Long getApplicableMerchant() { return applicableMerchant; }
    public void setApplicableMerchant(Long applicableMerchant) { this.applicableMerchant = applicableMerchant; }

    public LocalDateTime getExpireTime() { return expireTime; }
    public void setExpireTime(LocalDateTime expireTime) { this.expireTime = expireTime; }

    public Integer getValidHours() { return validHours; }
    public void setValidHours(Integer validHours) { this.validHours = validHours; }

    public boolean getIsForNewUser() { return isForNewUser; }
    public void setIsForNewUser(boolean isForNewUser) { this.isForNewUser = isForNewUser; }

    public LocalDateTime getClaimTime() { return claimTime; }
    public void setClaimTime(LocalDateTime claimTime) { this.claimTime = claimTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}