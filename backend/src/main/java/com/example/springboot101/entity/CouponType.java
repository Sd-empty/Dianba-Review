package com.example.springboot101.entity;

public enum CouponType {
    FIXED,   // 满减券（如满100减20）
    DISCOUNT,// 折扣券（如9折）
    TARGET,   // 固定金额券（如0.1元秒杀券）
    INVITATION_REWARD // 邀请奖励券
}