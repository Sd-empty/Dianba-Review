package com.example.springboot101.service;

import com.example.springboot101.entity.*;
import com.example.springboot101.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRewardRepository userRewardRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    private static final String REVIEW_REWARD_TYPE = "REVIEW_REWARD_COUPON";
    private static final int MIN_REVIEWS_FOR_REWARD = 3;
    private static final int MIN_CONTENT_LENGTH = 15;

    /**
     * 创建商户点评
     */
    @Transactional
    public Review createReview(User user, Long merchantId, String content, Long parentId, Long replyToUserId) {
        Review review = new Review();
        review.setUserId(user.getId());
        review.setMerchantId(merchantId);
        review.setContent(content);
        review.setCreatedAt(LocalDateTime.now());
        review.setParentId(parentId);
        review.setReplyToUserId(replyToUserId);

        Review savedReview = reviewRepository.save(review);

        // 检查是否满足奖励条件（仅针对顶级评论）
        if (parentId == null && content.length() >= MIN_CONTENT_LENGTH) {
            checkAndRewardUser(user.getId());
        }

        return savedReview;
    }

    /**
     * 检查并奖励用户
     */
    @Transactional
    public void checkAndRewardUser(Long userId) {
        // 检查用户是否已经领取过评论奖励
        if (userRewardRepository.existsByUserIdAndRewardType(userId, REVIEW_REWARD_TYPE)) {
            return;
        }

        // 检查用户有效评论是否达到条件
        long effectiveReviews = reviewRepository.countEffectiveReviewsByUserId(userId);

        if (effectiveReviews >= MIN_REVIEWS_FOR_REWARD) {
            // 创建奖励记录
            UserReward reward = new UserReward();
            reward.setUserId(userId);
            reward.setRewardType(REVIEW_REWARD_TYPE);
            reward.setClaimed(true);
            reward.setCreatedAt(LocalDateTime.now());
            userRewardRepository.save(reward);

            // 发放奖励优惠券
            issueRewardCoupon(userId);
        }
    }

    /**
     * 发放奖励优惠券
     */
    @Transactional
    protected void issueRewardCoupon(Long userId) {
        // 查找或创建奖励优惠券模板
        Coupon rewardCoupon = findOrCreateRewardCouponTemplate();

        // 创建用户优惠券关系
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(rewardCoupon.getId());
        userCoupon.setClaimTime(LocalDateTime.now());
        userCoupon.setStatus(CouponStatus.UNUSED);
        userCoupon.setExpireTime(LocalDateTime.now().plusDays(7)); // 7天有效期

        userCouponRepository.save(userCoupon);
    }

    /**
     * 查找或创建奖励优惠券模板
     */
    @Transactional
    protected Coupon findOrCreateRewardCouponTemplate() {
        // 尝试找到已存在的模板
        Optional<Coupon> existingCoupon = couponRepository.findByTitle("评论奖励券");

        if (existingCoupon.isPresent()) {
            return existingCoupon.get();
        }

        // 创建新的奖励券模板
        Coupon coupon = Coupon.builder()
                .setTitle("评论奖励券")
                .setDescription("发表3条有效点评的奖励，全场8折，最高抵扣20元")
                .setType(CouponType.DISCOUNT)
                .setDiscountRate(0.8f)
                .setMaxDiscount(new BigDecimal("20.00"))
                .setValidHours(7 * 24) // 7天有效期
                .build();

        return couponRepository.save(coupon);
    }

    /**
     * 获取商户的所有评论（树形结构）
     */
    public List<Map<String, Object>> getMerchantReviews(Long merchantId) {
        // 获取所有顶级评论
        List<Review> topLevelReviews = reviewRepository.findByMerchantIdAndParentIdIsNullOrderByCreatedAtDesc(merchantId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Review review : topLevelReviews) {
            Map<String, Object> reviewMap = convertReviewToMap(review);
            // 递归加载回复
            reviewMap.put("replies", getReviewReplies(review.getId()));
            result.add(reviewMap);
        }

        return result;
    }

    /**
     * 递归获取评论回复
     */
    private List<Map<String, Object>> getReviewReplies(Long parentId) {
        List<Review> replies = reviewRepository.findByParentIdOrderByCreatedAtAsc(parentId);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Review reply : replies) {
            Map<String, Object> replyMap = convertReviewToMap(reply);
            // 递归加载回复的回复
            replyMap.put("replies", getReviewReplies(reply.getId()));
            result.add(replyMap);
        }

        return result;
    }

    /**
     * 将评论实体转换为Map
     */
    private Map<String, Object> convertReviewToMap(Review review) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", review.getId());
        map.put("userId", review.getUserId());
        map.put("merchantId", review.getMerchantId());
        map.put("content", review.getContent());
        map.put("createdAt", review.getCreatedAt());
        map.put("parentId", review.getParentId());
        map.put("replyToUserId", review.getReplyToUserId());
        return map;
    }

    /**
     * 获取用户发表的评论
     */
    public List<Map<String, Object>> getUserReviews(Long userId) {
        // 组合现有查询方法获取用户的所有评论
        List<Review> reviews = new ArrayList<>();
        reviews.addAll(reviewRepository.findEffectiveReviewsByUserId(userId));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Review review : reviews) {
            result.add(convertReviewToMap(review));
        }
        return result;
    }
}
