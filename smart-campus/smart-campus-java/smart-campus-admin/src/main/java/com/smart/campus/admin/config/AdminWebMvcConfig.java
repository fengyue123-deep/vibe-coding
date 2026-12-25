package com.smart.campus.admin.config;

import com.smart.campus.admin.interceptor.AdminLoginInterceptor;
import com.smart.campus.admin.interceptor.AdminPermissionInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 管理端 Web 配置
 * 登录拦截器统一校验 adminToken；权限拦截器在其后校验接口级菜单授权。
 */
@Configuration
public class AdminWebMvcConfig implements WebMvcConfigurer {

    private static final String[] AUTH_WHITELIST = {
            "/adminAuth/login", "/adminAuth/captcha", "/error",
            "/resourceInfo/stream", "/resourceInfo/play/**",
            // 头像图片由 <img> 直接加载，无法携带 adminToken，按不可枚举的文件名校验
            "/adminProfile/avatar/**"
    };

    @Resource
    private AdminLoginInterceptor adminLoginInterceptor;

    @Resource
    private AdminPermissionInterceptor adminPermissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(adminLoginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(AUTH_WHITELIST)
                .order(0);
        registry.addInterceptor(adminPermissionInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(AUTH_WHITELIST)
                .order(1);
    }
}
