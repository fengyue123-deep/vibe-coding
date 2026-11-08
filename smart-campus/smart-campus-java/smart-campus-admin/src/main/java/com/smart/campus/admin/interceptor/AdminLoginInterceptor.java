package com.smart.campus.admin.interceptor;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.component.RedisComponent;
import com.smart.campus.enums.LoginTokenTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理后台登录拦截器
 * 读取请求头 adminToken，校验 Redis 登录态并写入登录上下文；放行登录 / 验证码接口。
 */
@Component
public class AdminLoginInterceptor implements HandlerInterceptor {

    @Resource
    private RedisComponent redisComponent;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(LoginTokenTypeEnum.ADMIN.getHeaderName());
        if (!StringUtils.hasText(token)) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "请先登录");
        }
        Long userId = redisComponent.getLoginUserId(LoginTokenTypeEnum.ADMIN, token);
        if (userId == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "登录已过期，请重新登录");
        }
        AdminLoginContext.setUserId(userId);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        AdminLoginContext.clear();
    }
}
