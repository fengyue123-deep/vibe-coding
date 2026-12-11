package com.smart.campus.web.context;

/**
 * 用户端登录上下文
 * 由登录拦截器写入当前登录学生用户 ID，业务代码统一从这里取，禁止再解析 token。
 */
public class StudentLoginContext {

    private static final ThreadLocal<Long> USER_ID_HOLDER = new ThreadLocal<>();

    private StudentLoginContext() {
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
