package com.example.springboot101.event;

import com.example.springboot101.service.VoucherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class VoucherGenerationListener {
    @Autowired
    private VoucherService voucherService;

    @EventListener
    @Transactional
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        voucherService.generateVoucher(event.orderId());
    }
}