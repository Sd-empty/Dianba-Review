package com.example.springboot101.controller;

import com.example.springboot101.entity.User;
import com.example.springboot101.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 创建点评或回复
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public Response createReview(
            @AuthenticationPrincipal User user,
            @RequestBody Map<String, Object> payload) {

        if (user == null) {
            return new Response(401, "用户未登录");
        }

        Long merchantId = Long.valueOf(payload.get("merchantId").toString());
        String content = (String) payload.get("content");

        // 处理回复场景
        Long parentId = payload.get("parentId") != null ?
                Long.valueOf(payload.get("parentId").toString()) : null;
        Long replyToUserId = payload.get("replyToUserId") != null ?
                Long.valueOf(payload.get("replyToUserId").toString()) : null;

        // 验证内容不为空
        if (content == null || content.trim().isEmpty()) {
            return new Response(400, "评论内容不能为空");
        }

        // 创建评论
        reviewService.createReview(user, merchantId, content, parentId, replyToUserId);
        return new Response(200, "评论成功");
    }

    /**
     * 获取商户的所有评论
     */
    @GetMapping("/merchant/{merchantId}")
    public Response getMerchantReviews(@PathVariable Long merchantId) {
        return new Response(200, "查询成功", reviewService.getMerchantReviews(merchantId));
    }

    /**
     * 获取用户的评论历史
     */
    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public Response getUserReviews(@AuthenticationPrincipal User user) {
        if (user == null) {
            return new Response(401, "用户未登录");
        }
        return new Response(200, "查询成功", reviewService.getUserReviews(user.getId()));
    }
}
