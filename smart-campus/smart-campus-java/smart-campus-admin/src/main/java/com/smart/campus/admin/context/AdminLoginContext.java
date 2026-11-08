package com.smart.campus.admin.context;

/**
 * 管理后台登录上下文
 * 由登录拦截器写入当前登录用户 ID，业务代码统一从这里取，禁止再解析 token。
 */
public class AdminLoginContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    private AdminLoginContext() {
    }

    public static void setUserId(Long userId) {
        USER_ID_HOLDER.set(userId);
    }

    public static Long getUserId() {
        return USER_ID_HOLDER.get();
    }

    public static void clear() {
        USER_ID_HOLDER.remove();
    }
}
