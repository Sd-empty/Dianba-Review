package com.example.springboot101.service;

import com.example.springboot101.entity.*;
import com.example.springboot101.event.OrderCreatedEvent;
import com.example.springboot101.repository.*;
import com.example.springboot101.strategy.CouponStrategy;
import com.example.springboot101.strategy.CouponStrategyFactory;
import com.example.springboot101.validation.CouponValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.springboot101.controller.OrderDetailVO;
import com.example.springboot101.entity.Voucher;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单业务服务实现
 * <p>
 * 处理订单创建、查询等核心业务流程，集成优惠券计算与事件发布机制
 * </p>
 *
 * @author YourName
 */
@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private DealPackageRepository dealPackageRepository;
    @Autowired
    private UserCouponRepository userCouponRepository;
    /*@Autowired
    private CouponStrategy couponStrategy;*/
    @Autowired
    private CouponStrategyFactory couponStrategyFactory; // 注入策略工厂
    @Autowired
    private ApplicationEventPublisher eventPublisher;
    @Autowired
    private MerchantRepository merchantRepository;
    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private List<CouponValidator> couponValidators; // Spring 会自动收集所有实现类

    /**
     * 创建订单核心方法
     * @param userId 用户ID
     * @param packageId 套餐ID
     * @param couponId 优惠券ID（可选）
     * @return 创建的订单实体
     * @throws IllegalArgumentException 当套餐无效或优惠券不适用时抛出
     */
    @Transactional
    public Order createOrder(Long userId, Long packageId, Long couponId) {
        // 校验套餐有效性
        DealPackage dealPackage = dealPackageRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("无效套餐"));

        // 获取并校验优惠券
        UserCoupon userCoupon = validateCoupon(userId, couponId, dealPackage);

        // 计算实际金额
        BigDecimal finalAmount = calculateFinalAmount(dealPackage.getPrice(), userCoupon);

        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setDealPackageId(packageId);
        order.setAmount(finalAmount);
        order.setCreateTime(LocalDateTime.now());
        order.setStatus(OrderStatus.CREATED);
        Order savedOrder = orderRepository.save(order);

        // 发布领域事件
        eventPublisher.publishEvent(new OrderCreatedEvent(savedOrder.getId(), couponId, userId));

        return savedOrder;
    }

    private UserCoupon validateCoupon(Long userId, Long couponId, DealPackage dealPackage) {
        if (couponId == null) return null;

        UserCoupon userCoupon = userCouponRepository.findById(couponId)
                .orElseThrow(() -> new IllegalArgumentException("优惠券不存在"));

        // 校验归属、状态、有效期等
        if (!userCoupon.getUserId().equals(userId)) {
            throw new IllegalArgumentException("优惠券不属于该用户");
        }
        // 其他校验逻辑...
        // 这里要用到校验模块的内容了
        // 获取优惠券实体和原始金额
        Coupon coupon = userCoupon.getCoupon();
        BigDecimal originalAmount = dealPackage.getPrice(); // 原始金额

        // 执行校验链
        for (CouponValidator validator : couponValidators) {
            validator.validate(coupon, dealPackage, originalAmount);
        }

        return userCoupon;
    }

    private BigDecimal calculateFinalAmount(BigDecimal original, UserCoupon userCoupon) {
        if (userCoupon == null) return original;

        Coupon coupon = userCoupon.getCoupon();
        // 通过工厂获取具体策略
        CouponStrategy strategy = couponStrategyFactory.getStrategy(coupon);
        return strategy.calculate(original, coupon);
    }

    /**
     * 查询订单详情
     * @param userId 用户ID
     * @param orderId 订单ID
     * @return 订单详情
     * @throws SecurityException 当订单不属于用户时抛出
     */
    public Order getOrder(Long userId, Long orderId) {
        return orderRepository.findById(orderId)
                .filter(order -> order.getUserId().equals(userId))
                .orElseThrow(SecurityException::new);
    }
    
    public List<OrderDetailVO> getMyOrders(Long userId) {
        List<Order> orders = orderRepository.findByUserIdOrderByCreateTimeDesc(userId);
        List<OrderDetailVO> result = new ArrayList<>();
        for (Order order : orders) {
            OrderDetailVO vo = new OrderDetailVO();
            vo.id = order.getId();
            vo.finalAmount = order.getAmount();
            vo.createTime = order.getCreateTime();
            vo.status = order.getStatus();
    
            // 查询套餐
            DealPackage dealPackage = dealPackageRepository.findById(order.getDealPackageId()).orElse(null);
            if (dealPackage != null) {
                vo.packageTitle = dealPackage.getTitle();
                vo.packageDescription = dealPackage.getDescription();
                vo.merchantId = dealPackage.getMerchantId();
            }
    
            // 查询商家
            if (vo.merchantId != null) {
                Merchant merchant = merchantRepository.findById(vo.merchantId).orElse(null);
                if (merchant != null) {
                    vo.merchantName = merchant.getName();
                    vo.merchantAddress = merchant.getAddress();
                }
            }
    
            // 查询券码
            List<Voucher> vouchers = voucherRepository.findByOrderId(order.getId());
            if (!vouchers.isEmpty()) {
                Voucher voucher = vouchers.get(0);
                OrderDetailVO.VoucherVO voucherVO = new OrderDetailVO.VoucherVO();
                voucherVO.code = voucher.getCode();
                voucherVO.expiryTime = voucher.getExpireTime() != null ? voucher.getExpireTime() : null;
                vo.voucher = voucherVO;
            }
            result.add(vo);
        }
        return result;
    }
}