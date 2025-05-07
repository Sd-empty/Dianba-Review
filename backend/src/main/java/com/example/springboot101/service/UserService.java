package com.example.springboot101.service;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 用户服务接口
 * <p>
 * 该接口定义了用户相关的业务逻辑方法，包括用户注册和登录功能。
 * </p>
 *
 * @author Xu&Sun
 */
public interface UserService {
    /**
     * 用户注册
     * <p>
     * 创建新用户账号，同时验证验证码是否正确。
     * </p>
     *
     * @param username 用户名
     * @param password 密码
     * @param captcha 用户输入的验证码
     * @param request HTTP请求对象，用于获取会话中存储的验证码
     * @throws IllegalArgumentException 当用户名已存在、验证码不正确或参数无效时抛出
     */
    void register(String username, String password, String captcha, HttpServletRequest request);

    /**
     * 用户登录
     * <p>
     * 验证用户凭据并生成JWT令牌。
     * </p>
     *
     * @param username 用户名
     * @param password 密码
     * @return 成功登录后生成的JWT令牌
     * @throws IllegalArgumentException 当用户名或密码不正确时抛出
     */
    String login(String username, String password);
    // 添加验证token的方法
    boolean validateToken(String token);

    // 添加从token获取用户名的方法
    String getUsernameFromToken(String token);
}
