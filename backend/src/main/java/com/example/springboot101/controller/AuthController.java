package com.example.springboot101.controller;

import com.example.springboot101.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.HashMap;

/**
 * 认证控制器
 * <p>
 * 该控制器提供用户认证相关的API接口，包括用户注册和登录功能。
 * </p>
 *
 * @author Xu&Zou&Sun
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
                          @RequestParam String password,
                          @RequestParam(required = false, defaultValue = "false") Boolean rememberMe,
                          HttpServletResponse response) {
        // 调用登录方法，并返回生成的 JWT Token
        String token = userService.login(username, password);
        
        // 创建存储 token 的 HttpOnly Cookie
        Cookie tokenCookie = new Cookie("auth_token", token);
        tokenCookie.setHttpOnly(true); // 防止JavaScript访问
        tokenCookie.setPath("/"); // 对整个应用可用
        
        // 根据是否"记住我"设置过期时间
        if (rememberMe) {
            tokenCookie.setMaxAge(30 * 24 * 60 * 60); // 30天
        } else {
            tokenCookie.setMaxAge(-1); // 浏览器关闭时过期
        }
        
        response.addCookie(tokenCookie);
        
        // 如果用户选择"记住我"，可以设置一个非HttpOnly的cookie来存储用户名
        if (rememberMe) {
            Cookie usernameCookie = new Cookie("remembered_user", username);
            usernameCookie.setPath("/");
            usernameCookie.setMaxAge(30 * 24 * 60 * 60); // 30天
            response.addCookie(usernameCookie);
        }
        
        // 返回成功响应，但不再在响应体中包含token
        return new Response(200, "Login successful");
    }
    
    // 登出接口
    @PostMapping("/logout")
    public Response logout(HttpServletResponse response) {
        // 清除认证Cookie
        Cookie tokenCookie = new Cookie("auth_token", null);
        tokenCookie.setHttpOnly(true);
        tokenCookie.setPath("/");
        tokenCookie.setMaxAge(0); // 立即过期
        response.addCookie(tokenCookie);
        
        // 清除记住用户名的Cookie
        Cookie usernameCookie = new Cookie("remembered_user", null);
        usernameCookie.setPath("/");
        usernameCookie.setMaxAge(0);
        response.addCookie(usernameCookie);
        
        return new Response(200, "Logout successful");
    }
    
    // 检查用户登录状态
    @GetMapping("/check")
    public Response checkLoginStatus(HttpServletRequest request) {
        // 从请求中获取auth_token cookie
        Cookie[] cookies = request.getCookies();
        String token = null;
        
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("auth_token".equals(cookie.getName())) {
                    token = cookie.getValue();
                    break;
                }
            }
        }
        
        // 验证token是否有效
        boolean isLoggedIn = token != null && userService.validateToken(token);
        String username = isLoggedIn ? userService.getUsernameFromToken(token) : "";
        
        // 确保返回的数据结构清晰
        Map<String, Object> data = new HashMap<>();
        data.put("isLoggedIn", isLoggedIn);
        data.put("username", username);
        
        return new Response(200, "Success", data);
    }
}
