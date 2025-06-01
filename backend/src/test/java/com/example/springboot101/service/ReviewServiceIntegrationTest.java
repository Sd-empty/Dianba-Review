package com.example.springboot101.service;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.Review;
import com.example.springboot101.entity.User;
import com.example.springboot101.entity.UserReward;
import com.example.springboot101.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@ActiveProfiles("test")
@Transactional
public class ReviewServiceIntegrationTest {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRewardRepository userRewardRepository;

    @Autowired
    private UserCouponRepository userCouponRepository;

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User testUser;
    private Long merchantId = 100L;

    @BeforeEach
    void setUp() {
        // 清除旧数据
        reviewRepository.deleteAll();
        userRewardRepository.deleteAll();
        userCouponRepository.deleteAll();

        // 创建测试用户 - 移除不存在的方法调用
        User user = new User();
        user.setUsername("testuser");
        user.setPassword(passwordEncoder.encode("password123"));
        // 移除有问题的字段设置
        testUser = userRepository.save(user);
    }

    @Test
    void testCreateReview_Success() {
        // 执行操作 - 创建评论
        String content = "这是一条内容超过15个字符的测试评论，用于测试评论创建功能";
        Review review = reviewService.createReview(testUser, merchantId, content, null, null);

        // 验证结果 - 评论创建成功
        assertNotNull(review);
        assertNotNull(review.getId());
        assertEquals(testUser.getId(), review.getUserId());
        assertEquals(merchantId, review.getMerchantId());
        assertEquals(content, review.getContent());
        assertNull(review.getParentId());
        assertNull(review.getReplyToUserId());

        // 验证数据库中存在该评论
        Optional<Review> savedReview = reviewRepository.findById(review.getId());
        assertTrue(savedReview.isPresent());
        assertEquals(content, savedReview.get().getContent());
    }

    @Test
    void testCreateReview_Reply() {
        // 先创建一条父评论
        Review parentReview = reviewService.createReview(testUser, merchantId, "这是一条父评论，后面会添加回复测试", null, null);

        // 创建回复评论
        String replyContent = "这是对父评论的回复";
        Review reply = reviewService.createReview(testUser, merchantId, replyContent, parentReview.getId(), testUser.getId());

        // 验证回复评论
        assertNotNull(reply);
        assertEquals(merchantId, reply.getMerchantId());
        assertEquals(replyContent, reply.getContent());
        assertEquals(parentReview.getId(), reply.getParentId());
        assertEquals(testUser.getId(), reply.getReplyToUserId());

        // 验证数据库存储
        Optional<Review> savedReply = reviewRepository.findById(reply.getId());
        assertTrue(savedReply.isPresent());
        assertEquals(parentReview.getId(), savedReply.get().getParentId());
    }

    @Test
    void testGetMerchantReviews() {
        // 创建测试数据
        Review mainReview = reviewService.createReview(testUser, merchantId, "这是主评论，会包含一些回复", null, null);
        Review reply1 = reviewService.createReview(testUser, merchantId, "回复1", mainReview.getId(), testUser.getId());
        Review reply2 = reviewService.createReview(testUser, merchantId, "回复2", mainReview.getId(), testUser.getId());

        // 获取商户评论
        List<Map<String, Object>> reviews = reviewService.getMerchantReviews(merchantId);

        // 验证评论结构
        assertNotNull(reviews);
        assertEquals(1, reviews.size()); // 一条主评论

        Map<String, Object> mainReviewMap = reviews.get(0);
        assertEquals(mainReview.getId(), mainReviewMap.get("id"));

        // 验证回复
        List<Map<String, Object>> replies = (List<Map<String, Object>>) mainReviewMap.get("replies");
        assertEquals(2, replies.size()); // 两条回复

        // 验证回复内容
        boolean foundReply1 = false;
        boolean foundReply2 = false;
        for (Map<String, Object> reply : replies) {
            if (reply.get("id").equals(reply1.getId())) {
                assertEquals("回复1", reply.get("content"));
                foundReply1 = true;
            } else if (reply.get("id").equals(reply2.getId())) {
                assertEquals("回复2", reply.get("content"));
                foundReply2 = true;
            }
        }
        assertTrue(foundReply1 && foundReply2);
    }

    @Test
    void testGetUserReviews() {
        // 创建不同商户的评论
        Review review1 = reviewService.createReview(testUser, 101L, "对商户101的评论，字数超过15个字符", null, null);
        Review review2 = reviewService.createReview(testUser, 102L, "对商户102的评论，字数超过15个字符", null, null);

        // 创建一条不满足"有效评论"条件的评论（字数少于15个字符）
        Review shortReview = reviewService.createReview(testUser, 103L, "字数不足", null, null);

        // 获取用户评论
        List<Map<String, Object>> userReviews = reviewService.getUserReviews(testUser.getId());

        // 验证结果 - 只应返回有效评论
        assertEquals(2, userReviews.size());

        // 验证评论内容
        boolean found1 = false;
        boolean found2 = false;
        for (Map<String, Object> review : userReviews) {
            if (review.get("id").equals(review1.getId())) {
                assertEquals(101L, review.get("merchantId"));
                found1 = true;
            } else if (review.get("id").equals(review2.getId())) {
                assertEquals(102L, review.get("merchantId"));
                found2 = true;
            }
        }
        assertTrue(found1 && found2);

        // 验证短评论不在结果中
        boolean foundShortReview = userReviews.stream()
                .anyMatch(r -> r.get("id").equals(shortReview.getId()));
        assertFalse(foundShortReview);
    }

    @Test
    void testRewardMechanism_FirstTimeReward() {
        // 验证初始状态 - 没有奖励记录
        assertFalse(userRewardRepository.existsByUserIdAndRewardType(testUser.getId(), "REVIEW_REWARD_COUPON"));
        assertEquals(0, userCouponRepository.findAll().size());

        // 创建3条有效评论（字数超过15）
        reviewService.createReview(testUser, 201L, "第一条有效评论，字数需要超过15个字符", null, null);
        reviewService.createReview(testUser, 202L, "第二条有效评论，字数需要超过15个字符", null, null);
        Review review3 = reviewService.createReview(testUser, 203L, "第三条有效评论，字数需要超过15个字符", null, null);

        // 验证用户已获得奖励
        assertTrue(userRewardRepository.existsByUserIdAndRewardType(testUser.getId(), "REVIEW_REWARD_COUPON"));

        // 验证已经创建了用户优惠券 - 修复泛型类型
        assertEquals(1, userCouponRepository.findAll().size());
    }

    @Test
    void testRewardMechanism_NoRewardForReplies() {
        // 创建一条主评论
        Review mainReview = reviewService.createReview(testUser, merchantId, "这是主评论，会包含一些回复", null, null);

        // 创建3条回复评论（字数超过15）
        String replyContent = "这是一条回复评论，字数超过15个字符";
        reviewService.createReview(testUser, merchantId, replyContent, mainReview.getId(), testUser.getId());
        reviewService.createReview(testUser, merchantId, replyContent, mainReview.getId(), testUser.getId());
        reviewService.createReview(testUser, merchantId, replyContent, mainReview.getId(), testUser.getId());

        // 验证用户没有获得奖励（因为都是回复，不是顶级评论）
        assertFalse(userRewardRepository.existsByUserIdAndRewardType(testUser.getId(), "REVIEW_REWARD_COUPON"));
        assertEquals(0, userCouponRepository.findAll().size());
    }

    @Test
    void testRewardMechanism_NoRewardForShortReviews() {
        // 创建3条短评论（字数少于15个字符）
        reviewService.createReview(testUser, 301L, "短评论1", null, null);
        reviewService.createReview(testUser, 302L, "短评论2", null, null);
        reviewService.createReview(testUser, 303L, "短评论3", null, null);

        // 验证用户没有获得奖励（因为评论字数不足）
        assertFalse(userRewardRepository.existsByUserIdAndRewardType(testUser.getId(), "REVIEW_REWARD_COUPON"));
        assertEquals(0, userCouponRepository.findAll().size());
    }

    @Test
    void testRewardMechanism_OnlyRewardOnce() {
        // 第一批评论 - 应该获得奖励
        reviewService.createReview(testUser, 401L, "第一批评论1，字数超过15个字符", null, null);
        reviewService.createReview(testUser, 402L, "第一批评论2，字数超过15个字符", null, null);
        reviewService.createReview(testUser, 403L, "第一批评论3，字数超过15个字符", null, null);

        // 验证用户已经获得奖励
        assertTrue(userRewardRepository.existsByUserIdAndRewardType(testUser.getId(), "REVIEW_REWARD_COUPON"));
        assertEquals(1, userCouponRepository.findAll().size());

        // 记录当前数量
        int initialCouponCount = userCouponRepository.findAll().size();

        // 第二批评论 - 不应该重复获得奖励
        reviewService.createReview(testUser, 404L, "第二批评论1，字数超过15个字符", null, null);
        reviewService.createReview(testUser, 405L, "第二批评论2，字数超过15个字符", null, null);
        reviewService.createReview(testUser, 406L, "第二批评论3，字数超过15个字符", null, null);

        // 验证没有增加新的优惠券
        assertEquals(initialCouponCount, userCouponRepository.findAll().size());
    }

    @Test
    void testNullUserId_GetUserReviews() {
        // 测试传入null值
        List<Map<String, Object>> result = reviewService.getUserReviews(null);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}