// OrderCreatedEvent.java
package com.example.springboot101.event;

public record OrderCreatedEvent(Long orderId, Long couponId, Long userId) {}