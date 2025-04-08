package com.example.springboot101.service;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户服务接口
 * <p>
 * 该接口定义了用户相关的业务逻辑方法，包括用户注册和登录功能。
 * </p>
 *
 * @author Twistzz
 */
public interface UserService {
    void register(String username, String password, String captcha, HttpServletRequest request);
    String login(String username, String password);
    
    // 添加验证token的方法
    boolean validateToken(String token);
    
    // 添加从token获取用户名的方法
    String getUsernameFromToken(String token);
}