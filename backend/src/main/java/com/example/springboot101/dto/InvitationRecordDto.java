package com.example.springboot101.dto;

import java.time.LocalDateTime;

public class InvitationRecordDto {
    private Long id;
    private Long inviterId;
    private Long inviteeId;
    private String inviteeUsername; // 假设我们想显示被邀请人的用户名
    private Long orderId;
    private Double orderAmount;
    private LocalDateTime orderTimestamp;
    private boolean isValid;
    private LocalDateTime createdAt;

    // Constructors, Getters, and Setters

    public InvitationRecordDto() {
    }

    public InvitationRecordDto(Long id, Long inviterId, Long inviteeId, String inviteeUsername, Long orderId, Double orderAmount, LocalDateTime orderTimestamp, boolean isValid, LocalDateTime createdAt) {
        this.id = id;
        this.inviterId = inviterId;
        this.inviteeId = inviteeId;
        this.inviteeUsername = inviteeUsername;
        this.orderId = orderId;
        this.orderAmount = orderAmount;
        this.orderTimestamp = orderTimestamp;
        this.isValid = isValid;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getInviterId() {
        return inviterId;
    }

    public void setInviterId(Long inviterId) {
        this.inviterId = inviterId;
    }

    public Long getInviteeId() {
        return inviteeId;
    }

    public void setInviteeId(Long inviteeId) {
        this.inviteeId = inviteeId;
    }

    public String getInviteeUsername() {
        return inviteeUsername;
    }

    public void setInviteeUsername(String inviteeUsername) {
        this.inviteeUsername = inviteeUsername;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Double getOrderAmount() {
        return orderAmount;
    }

    public void setOrderAmount(Double orderAmount) {
        this.orderAmount = orderAmount;
    }

    public LocalDateTime getOrderTimestamp() {
        return orderTimestamp;
    }

    public void setOrderTimestamp(LocalDateTime orderTimestamp) {
        this.orderTimestamp = orderTimestamp;
    }

    public boolean isValid() {
        return isValid;
    }

    public void setIsValid(boolean valid) {
        isValid = valid;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}