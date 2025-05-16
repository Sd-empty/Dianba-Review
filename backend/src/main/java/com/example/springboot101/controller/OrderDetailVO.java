package com.example.springboot101.controller;

import com.example.springboot101.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderDetailVO {
    public Long id;
    public String packageTitle;
    public String packageDescription;
    public BigDecimal finalAmount;
    public LocalDateTime createTime;
    public OrderStatus status;
    public Long merchantId;
    public String merchantName;
    public String merchantAddress;
    public VoucherVO voucher;

    public static class VoucherVO {
        public String code;
        public LocalDateTime expiryTime;
    }
}