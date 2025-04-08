package com.example.springboot101.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 对 CaptchaController 的单元测试类
 * 目标：
 * - 测试验证码生成接口是否能正常处理和响应
 * - 模拟异常场景验证健壮性
 * - 使用 mock 隔离依赖组件
 */
public class CaptchaControllerTest {

    private CaptchaController captchaController;
    private DefaultKaptcha kaptchaProducer;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private ServletOutputStream outputStream;

    /**
     * 初始化 mock 对象和 controller 实例，并通过反射注入依赖
     */
    @BeforeEach
    public void setUp() throws IOException {
        captchaController = new CaptchaController();

        // 创建 mock 对象
        kaptchaProducer = mock(DefaultKaptcha.class);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);

        // 自定义 ServletOutputStream 以模拟响应输出流
        outputStream = new ServletOutputStream() {
            private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

            @Override
            public void write(int b) {
                buffer.write(b);
            }

            @Override
            public boolean isReady() {
                return true;
            }

            @Override
            public void setWriteListener(WriteListener listener) {
                // 不做任何操作
            }
        };

        // 设置 mock 行为
        when(request.getSession()).thenReturn(session);
        when(response.getOutputStream()).thenReturn(outputStream);

        // 用反射注入 kaptchaProducer 到 controller
        try {
            var field = CaptchaController.class.getDeclaredField("kaptchaProducer");
            field.setAccessible(true);
            field.set(captchaController, kaptchaProducer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 测试验证码生成成功场景
     */
    @Test
    public void testGetCaptcha_Success() throws IOException {
        // 模拟验证码文本和图片
        when(kaptchaProducer.createText()).thenReturn("abcd");
        BufferedImage dummyImage = new BufferedImage(100, 50, BufferedImage.TYPE_INT_RGB);
        when(kaptchaProducer.createImage("abcd")).thenReturn(dummyImage);

        // 调用被测方法
        captchaController.getCaptcha(request, response);

        // 验证行为是否被正确调用
        verify(response).setContentType("image/jpeg");
        verify(session).setAttribute("captcha", "abcd");
    }

    /**
     * 测试输出流抛出 IOException 的异常场景
     */
    @Test
    public void testGetCaptcha_OutputStreamThrowsException() throws IOException {
        // 替换为会抛异常的响应流
        when(kaptchaProducer.createText()).thenReturn("fail");
        when(kaptchaProducer.createImage("fail")).thenReturn(
                new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB)
        );

        HttpServletResponse errorResponse = mock(HttpServletResponse.class);
        when(errorResponse.getOutputStream()).thenThrow(new IOException("Output error"));
        when(request.getSession()).thenReturn(session);

        // 断言抛出异常
        IOException thrown = assertThrows(IOException.class, () -> {
            captchaController.getCaptcha(request, errorResponse);
        });

        assertEquals("Output error", thrown.getMessage());
    }
}
