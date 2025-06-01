package com.example.springboot101.service;

import com.example.springboot101.entity.Coupon;
import com.example.springboot101.entity.Review;
import com.example.springboot101.entity.User;
import com.example.springboot101.entity.UserReward;
import com.example.springboot101.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserRewardRepository userRewardRepository;

    @Mock
    private CouponRepository couponRepository;

    @Mock
    private UserCouponRepository userCouponRepository;

    @InjectMocks
    private ReviewService reviewService;

    private User testUser;
    private Review testReview;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);

        // 创建测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testUser");

        // 创建测试评论
        testReview = new Review();
        testReview.setId(1L);
        testReview.setUserId(testUser.getId());
        testReview.setMerchantId(100L);
        testReview.setContent("这是一条测试评论");
        testReview.setCreatedAt(LocalDateTime.now()); // 使用LocalDateTime而非Date
    }

    @Test
    public void testCreateReview_Success() {
        // 准备测试数据
        // 长内容评论，确保会触发奖励检查
        String longContent = "这是一条测试评论，字数超过十五个字的长评论";
        testReview.setContent(longContent);

        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);
        when(userRewardRepository.existsByUserIdAndRewardType(anyLong(), anyString())).thenReturn(true);

        // 执行测试
        Review result = reviewService.createReview(testUser, 100L, longContent, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(testReview.getId(), result.getId());
        assertEquals(testUser.getId(), result.getUserId());
        assertEquals(100L, result.getMerchantId());
        assertEquals(longContent, result.getContent());

        // 验证交互
        verify(reviewRepository).save(any(Review.class));
        verify(userRewardRepository).existsByUserIdAndRewardType(anyLong(), anyString());
    }

    @Test
    public void testCreateReview_WithParentAndReplyToUser() {
        // 准备测试数据
        Long parentId = 5L;
        Long replyToUserId = 2L;

        // 模拟回复评论
        Review savedReply = new Review();
        savedReply.setId(2L);
        savedReply.setUserId(testUser.getId());
        savedReply.setMerchantId(100L);
        savedReply.setContent("回复评论");
        savedReply.setParentId(parentId);
        savedReply.setReplyToUserId(replyToUserId);

        when(reviewRepository.save(any(Review.class))).thenReturn(savedReply);

        // 执行测试
        Review result = reviewService.createReview(testUser, 100L, "回复评论", parentId, replyToUserId);

        // 验证结果
        assertNotNull(result);
        assertEquals(savedReply.getId(), result.getId());
        assertEquals(testUser.getId(), result.getUserId());
        assertEquals(parentId, result.getParentId());
        assertEquals(replyToUserId, result.getReplyToUserId());

        // 验证交互
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    public void testCheckAndRewardUser_FirstTimeReward() {
        // 准备测试数据
        when(userRewardRepository.existsByUserIdAndRewardType(1L, "REVIEW_REWARD_COUPON")).thenReturn(false);
        when(reviewRepository.countEffectiveReviewsByUserId(1L)).thenReturn(3L);

        // 模拟 Coupon 对象
        Coupon mockCoupon = new Coupon();
        mockCoupon.setId(123L);

        // 修复：模拟 findOrCreateRewardCouponTemplate 返回有效的 Coupon
        when(couponRepository.findByTitle(anyString())).thenReturn(Optional.of(mockCoupon));

        // 执行测试
        reviewService.checkAndRewardUser(1L);

        // 验证交互
        verify(userRewardRepository).existsByUserIdAndRewardType(1L, "REVIEW_REWARD_COUPON");
        verify(reviewRepository).countEffectiveReviewsByUserId(1L);
        verify(userRewardRepository).save(any(UserReward.class));
        verify(couponRepository).findByTitle(anyString());
        // 如果返回了优惠券模板，则不应再调用coupon保存
        verify(couponRepository, never()).save(any());
        verify(userCouponRepository).save(any());
    }

    @Test
    public void testCheckAndRewardUser_AlreadyRewarded() {
        // 准备测试数据
        when(userRewardRepository.existsByUserIdAndRewardType(1L, "REVIEW_REWARD_COUPON")).thenReturn(true);

        // 执行测试
        reviewService.checkAndRewardUser(1L);

        // 验证交互 - 只检查存在性，不执行后续逻辑
        verify(userRewardRepository).existsByUserIdAndRewardType(1L, "REVIEW_REWARD_COUPON");
        verify(reviewRepository, never()).countEffectiveReviewsByUserId(anyLong());
        verify(userRewardRepository, never()).save(any());
    }

    @Test
    public void testCheckAndRewardUser_NotEnoughReviews() {
        // 准备测试数据
        when(userRewardRepository.existsByUserIdAndRewardType(1L, "REVIEW_REWARD_COUPON")).thenReturn(false);
        when(reviewRepository.countEffectiveReviewsByUserId(1L)).thenReturn(2L); // 低于阈值

        // 执行测试
        reviewService.checkAndRewardUser(1L);

        // 验证交互 - 检查评论数量但不发奖
        verify(userRewardRepository).existsByUserIdAndRewardType(1L, "REVIEW_REWARD_COUPON");
        verify(reviewRepository).countEffectiveReviewsByUserId(1L);
        verify(userRewardRepository, never()).save(any());
    }

    @Test
    public void testGetMerchantReviews_Success() {
        // 准备测试数据 - 主评论
        List<Review> mainReviews = new ArrayList<>();
        Review review1 = new Review();
        review1.setId(1L);
        review1.setUserId(1L);
        review1.setMerchantId(100L);
        review1.setContent("主评论1");
        mainReviews.add(review1);

        // 准备测试数据 - 回复
        List<Review> replies = new ArrayList<>();
        Review reply1 = new Review();
        reply1.setId(2L);
        reply1.setUserId(2L);
        reply1.setMerchantId(100L);
        reply1.setContent("回复1");
        reply1.setParentId(1L);
        reply1.setReplyToUserId(1L);
        replies.add(reply1);

        when(reviewRepository.findByMerchantIdAndParentIdIsNullOrderByCreatedAtDesc(100L))
                .thenReturn(mainReviews);
        when(reviewRepository.findByParentIdOrderByCreatedAtAsc(1L))
                .thenReturn(replies);

        // 执行测试
        List<Map<String, Object>> result = reviewService.getMerchantReviews(100L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());

        Map<String, Object> reviewData = result.get(0);
        assertEquals(1L, reviewData.get("id"));
        assertEquals("主评论1", reviewData.get("content"));

        List<?> repliesData = (List<?>) reviewData.get("replies");
        assertNotNull(repliesData);
        assertEquals(1, repliesData.size());

        // 验证交互
        verify(reviewRepository).findByMerchantIdAndParentIdIsNullOrderByCreatedAtDesc(100L);
        verify(reviewRepository).findByParentIdOrderByCreatedAtAsc(1L);
    }

    @Test
    public void testGetMerchantReviews_NoReviews() {
        // 模拟没有评论的情况
        when(reviewRepository.findByMerchantIdAndParentIdIsNullOrderByCreatedAtDesc(100L))
                .thenReturn(Collections.emptyList());

        // 执行测试
        List<Map<String, Object>> result = reviewService.getMerchantReviews(100L);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证交互
        verify(reviewRepository).findByMerchantIdAndParentIdIsNullOrderByCreatedAtDesc(100L);
        verify(reviewRepository, never()).findByParentIdOrderByCreatedAtAsc(anyLong());
    }

    @Test
    public void testGetUserReviews_Success() {
        // 准备测试数据
        List<Review> effectiveReviews = new ArrayList<>();
        Review review1 = new Review();
        review1.setId(1L);
        review1.setUserId(1L);
        review1.setMerchantId(100L);
        review1.setContent("用户评论1");
        effectiveReviews.add(review1);

        Review review2 = new Review();
        review2.setId(2L);
        review2.setUserId(1L);
        review2.setMerchantId(101L);
        review2.setContent("用户评论2");
        effectiveReviews.add(review2);

        // 使用正确的 repository 方法
        when(reviewRepository.findEffectiveReviewsByUserId(1L))
                .thenReturn(effectiveReviews);

        // 执行测试
        List<Map<String, Object>> result = reviewService.getUserReviews(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals(1L, result.get(0).get("id"));
        assertEquals(100L, result.get(0).get("merchantId"));
        assertEquals("用户评论1", result.get(0).get("content"));

        // 验证交互
        verify(reviewRepository).findEffectiveReviewsByUserId(1L);
    }

    @Test
    public void testGetUserReviews_NoReviews() {
        // 模拟没有评论的情况
        when(reviewRepository.findEffectiveReviewsByUserId(1L))
                .thenReturn(Collections.emptyList());

        // 执行测试
        List<Map<String, Object>> result = reviewService.getUserReviews(1L);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 验证交互
        verify(reviewRepository).findEffectiveReviewsByUserId(1L);
    }

    @Test
    public void testGetUserReviews_NullUserId() {
        // 设置模拟行为：传入 null 时返回空列表
        when(reviewRepository.findEffectiveReviewsByUserId(null)).thenReturn(Collections.emptyList());

        // 执行测试
        List<Map<String, Object>> result = reviewService.getUserReviews(null);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // 正确的验证：当传入 null 时，应该调用 repository 方法
        verify(reviewRepository).findEffectiveReviewsByUserId(null);
    }
}