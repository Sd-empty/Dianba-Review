package com.example.springboot101.config;

import com.example.springboot101.entity.*;
import com.example.springboot101.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder; // 直接使用 BCryptPasswordEncoder

    @Autowired
    private MerchantRepository merchantRepository;

    @Autowired
    private DealPackageRepository dealPackageRepository;

    @Override
    public void run(String... args) throws Exception {

        // ------------------------------
        // 1. 初始化必要商家（仅套餐关联商家）
        // ------------------------------
        // 商家1：新发现（五角场万达店）- 关联2个套餐
        Merchant xinFaXian = createMinimalMerchantIfNotExists(
                "新发现（五角场万达店）",
                "中餐",
                "上海市杨浦区五角场万达广场"  // 地址为必要字段（根据实体类定义）
        );

        // 商家2：茶百道（五角场中心店）- 关联1个套餐
        Merchant chaBaiDao = createMinimalMerchantIfNotExists(
                "茶百道（五角场中心店）",
                "奶茶",
                "上海市杨浦区五角场中心"
        );

        // 商家3：喜茶（五角场万达店）- 关联1个套餐
        Merchant heeTea = createMinimalMerchantIfNotExists(
                "喜茶（五角场万达店）",
                "奶茶",
                "上海市杨浦区五角场万达广场"
        );
        // ------------------------------
        // 2. 初始化套餐（仅存储必要字段）
        // ------------------------------
        // 商家1的套餐
        createMinimalDealPackage(
                xinFaXian.getId(),
                "家庭小聚三人餐",
                new BigDecimal("199.00"),
                "中餐"
        );
        createMinimalDealPackage(
                xinFaXian.getId(),
                "招牌甄选三人餐",
                new BigDecimal("209.00"),
                "中餐"
        );

        // 商家2的套餐
        createMinimalDealPackage(
                chaBaiDao.getId(),
                "葡萄系列3选1",
                new BigDecimal("11.00"),
                "奶茶"
        );

        // 商家3的套餐
        createMinimalDealPackage(
                heeTea.getId(),
                "时令白芭乐2选1",
                new BigDecimal("19.00"),
                "奶茶"
        );

        // 初始化用户（无需邮箱字段）
        User amy = createUserIfNotExists("Amy_1", "amy123");
        User bob = createUserIfNotExists("Bob_2", "bob456");

        // 初始化优惠券模板
        Coupon secKillCoupon = initSecKillCoupon();       // 0.1元秒杀券
        Coupon halfDiscountCoupon = initHalfDiscountCoupon(); // 5折奖励券
        Coupon westernFoodCoupon = initWesternFoodCoupon();    // 西餐减150元券
        Coupon heeTeaCoupon = initHeeTeaCoupon(heeTea);              // 喜茶免单券
        Coupon sixDiscountCoupon = initSixDiscountCoupon();    // 6折奖励券

        // 为用户关联优惠券（假设用户Amy的ID=1，Bob的ID=2）
        assignCouponToUser(amy.getId(), secKillCoupon.getId());
        assignCouponToUser(amy.getId(), halfDiscountCoupon.getId());
        assignCouponToUser(amy.getId(), westernFoodCoupon.getId());
        assignCouponToUser(bob.getId(), heeTeaCoupon.getId());
        assignCouponToUser(bob.getId(), sixDiscountCoupon.getId());
    }


    //-----------------------------------------
    // 用户初始化方法（适配 Optional 返回值）
    //-----------------------------------------
    private User createUserIfNotExists(String username, String rawPassword) {
        // 1. 检查用户是否存在
        User existingUser = userRepository.findByUsername(username);
        if (existingUser!=null) {
            return existingUser;
        }

        // 2. 校验用户名和密码格式（可选）
        if (!username.matches("^[a-zA-Z0-9_]{4,20}$")) {
            throw new IllegalArgumentException("Invalid username");
        }
        if (!rawPassword.matches("^(?=.*[A-Za-z])(?=.*\\d).{6,}$")) {
            throw new IllegalArgumentException("Invalid password");
        }

        // 3. 加密密码并创建用户
        String encodedPassword = passwordEncoder.encode(rawPassword);
        User user = new User(username, encodedPassword);
        return userRepository.save(user);
    }


    // 初始化：0.1元秒杀券（TARGET类型）
    private Coupon initSecKillCoupon() {
        if (!couponRepository.existsByTitle("0.1元秒杀券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("0.1元秒杀券")
                    .setType(CouponType.TARGET)
                    .setFixedPrice(new BigDecimal("0.1"))     // 固定价格0.1元
                    .setMaxDiscount(new BigDecimal("20"))     // 最高抵扣20元
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("0.1元秒杀券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：5折奖励券（DISCOUNT类型）
    private Coupon initHalfDiscountCoupon() {
        if (!couponRepository.existsByTitle("5折奖励券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("5折奖励券")
                    .setType(CouponType.DISCOUNT)
                    .setDiscountRate(0.5f)    // 5折
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("5折奖励券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：西餐减150元券（FIXED类型）
    private Coupon initWesternFoodCoupon() {
        if (!couponRepository.existsByTitle("西餐减150元券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("西餐减150元券")
                    .setType(CouponType.FIXED)
                    .setMaxDiscount(new BigDecimal("150"))    // 满减150元
                    .setApplicableCategory("西餐")            // 适用品类
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("西餐减150元券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：喜茶免单券（TARGET类型）
    private Coupon initHeeTeaCoupon(Merchant heeTea) {
        if (!couponRepository.existsByTitle("喜茶免单券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("喜茶免单券")
                    .setType(CouponType.TARGET)
                    .setFixedPrice(BigDecimal.ZERO)           // 固定价格0元（免单）
                    .setMaxDiscount(new BigDecimal("20"))     // 最高抵扣20元
                    .setApplicableMerchant(heeTea.getId())              // 喜茶五角场万达店ID假设为456
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("喜茶免单券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 初始化：6折奖励券（DISCOUNT类型）
    private Coupon initSixDiscountCoupon() {
        if (!couponRepository.existsByTitle("6折奖励券")) {
            Coupon coupon = Coupon.builder()
                    .setTitle("6折奖励券")
                    .setType(CouponType.DISCOUNT)
                    .setDiscountRate(0.6f)    // 6折
                    .build();
            return couponRepository.save(coupon);
        }
        return couponRepository.findByTitle("6折奖励券").orElseThrow(() -> new RuntimeException("券不存在"));
    }

    // 为用户分配优惠券
    private void assignCouponToUser(Long userId, Long couponId) {
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCouponRepository.save(userCoupon);
    }

    //-----------------------------------------
    // 商家初始化方法（仅存储必要字段）
    //-----------------------------------------
    private Merchant createMinimalMerchantIfNotExists(String name, String category, String address) {
        Merchant existingMerchant = merchantRepository.findByName(name);
        if (existingMerchant != null) return existingMerchant;

        Merchant merchant = new Merchant();
        merchant.setName(name);
        merchant.setCategory(category);
        merchant.setAddress(address);

        // 设置默认值（非空字段必须赋值）
        merchant.setAverageCost(0.0);    // 默认值
        merchant.setRating(5.0);         // 默认评分
        merchant.setPrice(0.0);          // 默认价格

        return merchantRepository.save(merchant);
    }

    //-----------------------------------------
    // 套餐初始化方法（仅存储必要字段）
    //-----------------------------------------
    private void createMinimalDealPackage(
            Long merchantId,
            String title,
            BigDecimal price,
            String category
    ) {
        if (dealPackageRepository.existsByTitleAndMerchantId(title, merchantId)) return;

        DealPackage dealPackage = new DealPackage();
        dealPackage.setMerchantId(merchantId);
        dealPackage.setTitle(title);
        dealPackage.setPrice(price);
        dealPackage.setCategory(category);
        dealPackage.setSales(0); // 销量初始化为0

        dealPackageRepository.save(dealPackage);
    }
}