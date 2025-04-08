package com.example.springboot101.service;

import jakarta.servlet.http.HttpServletRequest;

public interface UserService {
    void register(String username, String password, String captcha, HttpServletRequest request);
    String login(String username, String password);
    
    // 添加验证token的方法
    boolean validateToken(String token);
    
    // 添加从token获取用户名的方法
    String getUsernameFromToken(String token);
}