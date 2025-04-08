package com.example.springboot101.controller;

import com.example.springboot101.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 认证控制器
 * <p>
 * 该控制器提供用户认证相关的API接口，包括用户注册和登录功能。
 * </p>
 *
 * @author Xu&Zou
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户注册接口
     * <p>
     * 处理用户注册请求，验证验证码并创建新用户账号。
     * </p>
     *
     * @param username 用户名
     * @param password 用户密码
     * @param captcha 用户输入的验证码
     * @param request HTTP请求对象，用于获取会话中存储的验证码
     * @return 包含注册结果的响应对象
     * @throws IllegalArgumentException 如果用户名已存在、验证码不正确或参数无效
     */
    @PostMapping("/register")
    public Response register(@RequestParam String username,
                             @RequestParam String password,
                             @RequestParam String captcha,
                             HttpServletRequest request) {
        userService.register(username, password, captcha, request); // 调用注册方法
        return new Response(200, "Registration successful");
    }

    /**
     * 用户登录接口
     * <p>
     * 处理用户登录请求，验证用户凭据并生成JWT令牌。
     * </p>
     *
     * @param username 用户名
     * @param password 用户密码
     * @return 包含登录结果和JWT令牌的响应对象
     * @throws IllegalArgumentException 如果用户名或密码不正确
     */
    @PostMapping("/login")
    public Response login(@RequestParam String username,
                          @RequestParam String password) {
        // 调用登录方法，并返回生成的 JWT Token
        String token = userService.login(username, password);
        return new Response(200, "Login successful", token); // 返回 token
    }
}
