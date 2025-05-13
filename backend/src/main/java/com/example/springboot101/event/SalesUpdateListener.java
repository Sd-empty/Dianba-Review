// SalesUpdateListener.java
package com.example.springboot101.event;

import com.example.springboot101.repository.DealPackageRepository;
import com.example.springboot101.service.DealPackageService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import com.example.springboot101.service.OrderService;

@Component
public class SalesUpdateListener {
    private final DealPackageService dealPackageService;
    private final OrderService orderService;


    public SalesUpdateListener(DealPackageService dealPackageService,OrderService orderService) {
        this.dealPackageService = dealPackageService;
        this.orderService = orderService;
    }

    @EventListener
    public void handleOrderCreated(OrderCreatedEvent event) {
        // 根据订单ID获取套餐ID（需实现）
        Long packageId = getPackageIdByOrder(event.orderId(),event.userId());
        dealPackageService.increaseSales(packageId, 1);
    }

    private Long getPackageIdByOrder(Long orderId,Long userId) {
        // 实际需查询订单获取套餐ID
        return orderService.getOrder(userId,orderId).getDealPackageId();
    }
}