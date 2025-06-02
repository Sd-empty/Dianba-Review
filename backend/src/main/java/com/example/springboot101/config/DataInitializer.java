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
                "新发现（五角场万达店）",          // name
                "中餐",                           // category
                "上海市杨浦区五角场万达广场1号",    // address
                120.0,                          // averageCost
                4.8,                           // rating
                98.0,                          // price
                "/merchants/huoguo1.jpg,/merchants/huoguo2.jpg,/merchants/huoguo3.jpg",  // images
                "10:00-22:00",                // businessHours
                "010-12345678",               // phone
                "/merchants/huoguo1.jpg",     // coverImageUrl
                188.0,                        // maxPrice
                68.0                          // minPrice
        );
        
        // 商家2：喜茶（五角场万达店）- 关联1个套餐
        Merchant heeTea = createMinimalMerchantIfNotExists(
                "喜茶（五角场万达店）",
                "奶茶",
                "上海市杨浦区五角场万达广场2号",
                45.0,
                4.5,
                35.0,
                "/merchants/xingbake1.jpg,/merchants/xingbake2.jpg,/merchants/xingbake3.jpg",
                "08:00-21:00",
                "010-87654321",
                "/merchants/xingbake1.jpg",
                58.0,
                28.0
        );
        
        // 商家3：茶百道（五角场中心店）- 关联1个套餐
        Merchant chaBaiDao = createMinimalMerchantIfNotExists(
                "茶百道（五角场中心店）",
                "奶茶",
                "上海市杨浦区五角场苏宁易购2号",
                25.0,
                4.4,
                20.0,
                "/merchants/chabaidao1.jpg,/merchants/chabaidao2.jpg,/merchants/chabaidao3.jpg",
                "09:00-22:00",
                "010-34567890",
                "/merchants/chabaidao1.jpg",
                35.0,
                12.0
        );

        // 新增商家4：美食小站（测试邀请功能）- 关联2个测试套餐
        Merchant testMerchant = createMinimalMerchantIfNotExists(
                "美食小站（测试店）",
                "快餐",
                "上海市杨浦区五角场测试路1号",
                30.0,
                4.6,
                25.0,
                "/merchants/test1.jpg,/merchants/test2.jpg,/merchants/test3.jpg",
                "09:00-21:00",
                "010-99999999",
                "/merchants/test1.jpg",
                50.0,
                15.0
        );

        // ------------------------------
        // 2. 初始化套餐（仅存储必要字段）
        // ------------------------------
        // 商家1的套餐
        createMinimalDealPackage(
                xinFaXian.getId(),
                "家庭小聚三人餐",
                199.00,  // 改为 Double
                "中餐",
                "经典三人套餐，包含招牌红烧肉一份、宫保鸡丁一份、干煸四季豆一份、米饭三份、饮料三杯，满足家庭聚餐需求。"
        );
        createMinimalDealPackage(
                xinFaXian.getId(),
                "招牌甄选三人餐",
                209.00,  // 改为 Double
                "中餐",
                "招牌精选三人套餐，包含特色东坡肉一份、麻婆豆腐一份、清炒时蔬一份、米饭三份、甜点三份，尽享美味佳肴。"
        );
    
        // 商家2的套餐
        createMinimalDealPackage(
                chaBaiDao.getId(),
                "葡萄系列3选1",
                11.00,   // 改为 Double
                "奶茶",
                "精选优质葡萄，三种口味任选其一：葡萄奶茶、葡萄果茶、葡萄冰沙，清爽解渴。"
        );
    
        // 商家3的套餐
        createMinimalDealPackage(
                heeTea.getId(),
                "时令白芭乐2选1",
                19.00,   // 改为 Double
                "奶茶",
                "新鲜白芭乐季节限定，两种口味任选其一：白芭乐多多、白芭乐清茶，口感清新自然。"
        );


        // 新增测试商家的套餐
        createMinimalDealPackage(
                testMerchant.getId(),
                "超值特惠套餐",
                9.9,     // 用于测试的9.9元套餐
                "快餐",
                "超值特惠套餐，包含汉堡一个、薯条一份、可乐一杯，物美价廉的选择。"
        );
        createMinimalDealPackage(
                testMerchant.getId(),
                "经典双人套餐",
                25.0,    // 用于测试的25元套餐
                "快餐",
                "经典双人套餐，包含汉堡两个、薯条两份、鸡翅四个、饮料两杯，适合双人享用。"
        );

        // 初始化用户（无需邮箱字段）
        User amy = createUserIfNotExists("Amy_1", "amy123");
        User bob = createUserIfNotExists("Bob_2", "bob456");

        // 新增测试用户 A、B、C、D、E
        User userA = createUserIfNotExists("userA", "AAA123");
        User userB = createUserIfNotExists("userB", "BBB123");
        User userC = createUserIfNotExists("userC", "CCC123");
        User userD = createUserIfNotExists("userD", "DDD123");
        User userE = createUserIfNotExists("userE", "EEE123");

        // 初始化优惠券模板
        Coupon secKillCoupon = initSecKillCoupon();       // 0.1元秒杀券
        Coupon halfDiscountCoupon = initHalfDiscountCoupon(); // 5折奖励券
        Coupon westernFoodCoupon = initWesternFoodCoupon();    // 西餐减150元券
        Coupon heeTeaCoupon = initHeeTeaCoupon(heeTea);              // 喜茶免单券
        Coupon sixDiscountCoupon = initSixDiscountCoupon();    // 6折奖励券

        // 初始化新人优惠券
        initNewUserCoupons();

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

    // 初始化新人优惠券
private void initNewUserCoupons() {
    // 1. 新人KFC9折券
    if (!couponRepository.existsByTitle("新人KFC9折券")) {
        Coupon kfcCoupon = Coupon.builder()
                .setTitle("新人KFC9折券")
                .setDescription("满10元可用、整单9折券、仅限KFC南区店使用")
                .setType(CouponType.DISCOUNT)
                .setThreshold(new BigDecimal("10"))
                .setDiscountRate(0.9f)
                .setApplicableMerchant(5L) // 假设KFC南区店的ID为5
                .setValidHours(7 * 24) // 7天有效期
                .setTotalQuota(10000)
                .setUserLimit(1)
                .setIsForNewUser(true)
                .build();
        couponRepository.save(kfcCoupon);
    }
    
    // 2. 新人奶茶免单券
    if (!couponRepository.existsByTitle("新人奶茶免单券")) {
        Coupon milkTeaCoupon = Coupon.builder()
                .setTitle("新人奶茶免单券")
                .setDescription("无门槛免单券、最高抵扣15元、适用品类：奶茶")
                .setType(CouponType.FIXED)
                .setThreshold(new BigDecimal("0"))
                .setMaxDiscount(new BigDecimal("15"))
                .setApplicableCategory("奶茶")
                .setValidHours(7 * 24) // 7天有效期
                .setTotalQuota(100)
                .setUserLimit(1)
                .setIsForNewUser(true)
                .build();
        couponRepository.save(milkTeaCoupon);
    }
    
    // 3. 新人100元优惠券
    if (!couponRepository.existsByTitle("新人100元优惠券")) {
        Coupon bigCoupon = Coupon.builder()
                .setTitle("新人100元优惠券")
                .setDescription("满200减100元券、全品类通用")
                .setType(CouponType.FIXED)
                .setThreshold(new BigDecimal("200"))
                .setMaxDiscount(new BigDecimal("100"))
                .setValidHours(24) // 1天有效期
                .setTotalQuota(1)
                .setUserLimit(1)
                .setIsForNewUser(true)
                .build();
        couponRepository.save(bigCoupon);
    }
}


    
    //-----------------------------------------
    // 商家初始化方法（仅存储必要字段）
    //-----------------------------------------
    private Merchant createMinimalMerchantIfNotExists(String name, String category, String address, Double averageCost, Double rating, Double price, String images, String businessHours, String phone, String coverImageUrl, Double maxPrice, Double minPrice) {
        Merchant existingMerchant = merchantRepository.findByName(name);
        if (existingMerchant != null) return existingMerchant;
    
        Merchant merchant = new Merchant();
        merchant.setName(name);
        merchant.setCategory(category);
        merchant.setAddress(address);
        merchant.setAverageCost(averageCost);   
        merchant.setRating(rating);         
        merchant.setPrice(price);
        merchant.setImages(images);
        merchant.setBusinessHours(businessHours);
        merchant.setPhone(phone);
        merchant.setCoverImageUrl(coverImageUrl);       
        merchant.setMaxPrice(maxPrice);
        merchant.setMinPrice(minPrice);
    
        // 添加默认值，避免 null 或 0.0
        if (merchant.getAverageCost() == null || merchant.getAverageCost() == 0.0) {
            merchant.setAverageCost(50.0);  // 设置默认均价
        }
        if (merchant.getRating() == null || merchant.getRating() == 0.0) {
            merchant.setRating(4.5);  // 设置默认评分
        }
        if (merchant.getPrice() == null || merchant.getPrice() == 0.0) {
            merchant.setPrice(30.0);  // 设置默认价格
        }
        if (merchant.getMaxPrice() == null || merchant.getMaxPrice() == 0.0) {
            merchant.setMaxPrice(100.0);  // 设置默认最高价
        }
        if (merchant.getMinPrice() == null || merchant.getMinPrice() == 0.0) {
            merchant.setMinPrice(20.0);  // 设置默认最低价
        }
    
        return merchantRepository.save(merchant);
    }

    //-----------------------------------------
    // 套餐初始化方法（仅存储必要字段）
    //-----------------------------------------
    private void createMinimalDealPackage(
            Long merchantId,
            String title,
            Double price,
            String category,
            String description
    ) {
        if (dealPackageRepository.existsByTitleAndMerchantId(title, merchantId)) return;
    
        DealPackage dealPackage = new DealPackage();
        dealPackage.setMerchantId(merchantId);
        dealPackage.setTitle(title);
        dealPackage.setPrice(new BigDecimal(String.valueOf(price)));  // 将 Double 转换为 BigDecimal
        dealPackage.setCategory(category);
        dealPackage.setDescription(description);
        dealPackage.setSales(0);
    
        dealPackageRepository.save(dealPackage);
    }
}