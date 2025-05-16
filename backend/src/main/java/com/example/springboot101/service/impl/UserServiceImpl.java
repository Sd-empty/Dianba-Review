package com.example.springboot101.service.impl;

import com.example.springboot101.entity.User;
import com.example.springboot101.exception.InvalidPasswordException;
import com.example.springboot101.exception.InvalidUsernameException;
import com.example.springboot101.exception.PasswordIncorrectException;
import com.example.springboot101.repository.UserRepository;
import com.example.springboot101.service.UserService;
import com.example.springboot101.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void register(String username, String password, String captcha, HttpServletRequest request) {
        // 验证码校验
        String sessionCaptcha = (String) request.getSession().getAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            throw new IllegalArgumentException("验证码不正确");
        }

        // 用户名格式校验
        if (!username.matches("^[a-zA-Z0-9_]{4,20}$")) {
            throw new InvalidUsernameException("用户名只能包含字母、数字和下划线，长度在4-20之间");
        }

        // 密码格式校验
        if (!password.matches("^(?=.*[A-Za-z])(?=.*\\d).{6,}$")) {
            throw new InvalidPasswordException("密码至少6位，必须包含字母和数字");
        }

        // 检查用户名是否已存在
        if (userRepository.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }

        // 密码加密
        String encodedPassword = passwordEncoder.encode(password);

        // 创建用户
        User user = new User(username, encodedPassword);
        userRepository.save(user);
    }

    @Override
    public String login(String username, String password) {
        // 查找用户
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new InvalidUsernameException("用户名不存在");
        }

        // 验证密码
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new PasswordIncorrectException("密码不正确");
        }

        // 生成 JWT 令牌
        return JwtUtil.generateToken(username);
    }

    @Override
    public boolean validateToken(String token) {
        return JwtUtil.validateToken(token);
    }

    @Override
    public String getUsernameFromToken(String token) {
        return JwtUtil.parseToken(token);
    }
}