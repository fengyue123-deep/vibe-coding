package com.smart.campus.web.config;

import com.smart.campus.web.interceptor.StudentLoginInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 用户端 Web 配置
 * 登录拦截器统一校验 studentToken；登录、验证码、退出登录接口放行。
 */
@Configuration
public class StudentWebMvcConfig implements WebMvcConfigurer {

    private static final String[] AUTH_WHITELIST = {
            "/studentAuth/login", "/studentAuth/captcha", "/studentAuth/logout", "/error",
            // 视频播放器无法携带 studentToken，改用短期播放凭证访问视频流
            "/courseInfo/stream", "/courseInfo/play/**"
    };

    @Resource
    private StudentLoginInterceptor studentLoginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(studentLoginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(AUTH_WHITELIST)
                .order(0);
    }
}
