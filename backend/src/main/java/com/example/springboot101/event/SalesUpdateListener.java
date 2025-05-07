// SalesUpdateListener.java
package com.example.springboot101.event;

import com.example.springboot101.repository.DealPackageRepository;
import com.example.springboot101.service.DealPackageService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class SalesUpdateListener {
    private final DealPackageService dealPackageService;

    public SalesUpdateListener(DealPackageService dealPackageService) {
        this.dealPackageService = dealPackageService;
    }

    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        // 根据订单ID获取套餐ID（需实现）
        Long packageId = getPackageIdByOrder(event.orderId());
        dealPackageService.increaseSales(packageId, 1);
    }

    private Long getPackageIdByOrder(Long orderId) {
        // 实际需查询订单获取套餐ID
        return 1L;
    }
}