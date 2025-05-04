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
    /**
     * 用户注册
     * <p>
     * 注册新用户并验证验证码是否正确。验证码与请求中的会话属性进行比较。
     * </p>
     *
     * @param username 用户名
     * @param password 用户密码
     * @param captcha 用户输入的验证码
     * @param request HTTP请求对象，用于获取会话中存储的验证码
     * @throws IllegalArgumentException 如果用户名已存在、验证码不正确或参数无效
     */
    void register(String username, String password, String captcha, HttpServletRequest request);

    /**
     * 用户登录
     * <p>
     * 验证用户凭据并在成功时生成JWT令牌。
     * </p>
     *
     * @param username 用户名
     * @param password 用户密码
     * @return 生成的JWT令牌，用于后续认证
     * @throws IllegalArgumentException 如果用户名或密码不正确
     */
    String login(String username, String password);
    // 添加验证token的方法
    boolean validateToken(String token);

    // 添加从token获取用户名的方法
    String getUsernameFromToken(String token);
}
