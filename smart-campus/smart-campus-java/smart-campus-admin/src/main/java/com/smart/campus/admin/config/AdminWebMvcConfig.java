package com.smart.campus.admin.config;

import com.smart.campus.admin.interceptor.AdminLoginInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 管理端 Web 配置
 * 除登录与验证码接口外，其余接口统一校验 adminToken。
 */
@Configuration
public class AdminWebMvcConfig implements WebMvcConfigurer {

    @Resource
    private AdminLoginInterceptor adminLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/adminAuth/login", "/adminAuth/captcha", "/error",
                        "/resourceInfo/stream", "/resourceInfo/play/**");
    }
}
