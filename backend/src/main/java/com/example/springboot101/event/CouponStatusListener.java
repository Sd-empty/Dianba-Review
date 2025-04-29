// CouponStatusListener.java
package com.example.springboot101.event;

import com.example.springboot101.repository.UserCouponRepository;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class CouponStatusListener {
    private final UserCouponRepository userCouponRepo;

    public CouponStatusListener(UserCouponRepository userCouponRepo) {
        this.userCouponRepo = userCouponRepo;
    }

    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        if (event.couponId() != null) {
            userCouponRepo.markAsUsed(event.couponId());
        }
    }
}