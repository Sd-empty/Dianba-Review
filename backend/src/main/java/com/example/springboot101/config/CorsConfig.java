package com.example.springboot101.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

@Configuration
public class CorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        // 允许跨域的源 - 确保这些是精确的源，不要使用通配符
        config.addAllowedOrigin("http://localhost:5173"); // 默认的 Vite 开发服务器地址
        config.addAllowedOrigin("http://localhost:3000"); // 如果您使用的是其他端口
        config.addAllowedOrigin("http://127.0.0.1:5173"); // 使用 IP 地址访问
        
        // 允许跨域的HTTP方法
        config.addAllowedMethod("*");
        
        // 允许跨域的头信息
        config.addAllowedHeader("*");
        
        // 允许携带凭证信息（如Cookie）- 这一行非常重要
        config.setAllowCredentials(true);
        
        // 预检请求的有效期，单位为秒
        config.setMaxAge(3600L);
        
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}