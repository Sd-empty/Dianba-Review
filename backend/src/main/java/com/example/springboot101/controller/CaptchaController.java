package com.example.springboot101.controller;

import com.google.code.kaptcha.impl.DefaultKaptcha;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.image.BufferedImage;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * 验证码控制器
 * <p>
 * 该控制器负责生成图形验证码并将其发送给客户端，同时在会话中保存验证码文本用于后续验证。
 * </p>
 *
 * @author Xu&Zou
 */
@RestController
public class CaptchaController {

    @Autowired
    private DefaultKaptcha kaptchaProducer;

    /**
     * 生成验证码图片并输出到响应流中
     * <p>
     * 该方法会生成一个随机验证码文本，然后创建对应的图片，并将验证码文本存储到会话中供后续验证使用。
     * 生成的图片会直接写入响应输出流，以便在前端显示。
     * </p>
     *
     * @param request HTTP请求对象，用于存储生成的验证码文本到会话中
     * @param response HTTP响应对象，用于设置内容类型和输出验证码图片
     * @throws IOException 如果在生成或写入验证码图片时发生I/O错误
     */
    @GetMapping("/api/captcha")
    public void getCaptcha(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 告诉浏览器，这是一张图片
        response.setContentType("image/jpeg");

        // 生成验证码文本
        String text = kaptchaProducer.createText();
        // 生成图片
        BufferedImage image = kaptchaProducer.createImage(text);

        // 将验证码存入 Session 或 Redis，供后面校验使用
        request.getSession().setAttribute("captcha", text);

        // 写入 response 输出流，让前端显示验证码图片
        ImageIO.write(image, "jpg", response.getOutputStream());
    }
}
