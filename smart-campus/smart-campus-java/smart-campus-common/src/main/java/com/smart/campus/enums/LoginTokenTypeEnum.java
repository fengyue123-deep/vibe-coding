package com.smart.campus.enums;

import java.time.Duration;

/**
 * 登录 token 类型
 * 管理端与用户端使用不同的请求头与 Redis 前缀，互不串用。
 */
public enum LoginTokenTypeEnum {

    /**
     * 管理后台：请求头 adminToken
     */
    ADMIN("adminToken", "smart-campus:admin:token:", Duration.ofDays(7)),

    /**
     * 学生端：请求头 studentToken
     */
    STUDENT("studentToken", "smart-campus:student:token:", Duration.ofDays(7));

    private final String headerName;

    private final String tokenPrefix;

    private final Duration expire;

    LoginTokenTypeEnum(String headerName, String tokenPrefix, Duration expire) {
        this.headerName = headerName;
        this.tokenPrefix = tokenPrefix;
        this.expire = expire;
    }

    public String getHeaderName() {
        return headerName;
    }

    public String getTokenPrefix() {
        return tokenPrefix;
    }

    public Duration getExpire() {
        return expire;
    }
}
