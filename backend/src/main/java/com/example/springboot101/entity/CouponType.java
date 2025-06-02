package com.example.springboot101.entity;

public enum CouponType {
    DISCOUNT, // 打折券
    FIXED,    // 满减券
    TARGET,   // 固定金额券 (秒杀券)
    NEW_USER, // 新用户专享券
    INVITATION_REWARD // 邀请奖励券
}