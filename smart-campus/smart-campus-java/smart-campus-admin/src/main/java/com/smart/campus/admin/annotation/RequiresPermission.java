package com.smart.campus.admin.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 管理端接口权限注解
 * 注解值为后端菜单权限编码（sys_menu.permission_code），与前端菜单编码一一对应。
 * 可标注在 Controller 类或方法上，方法级优先级高于类级；未标注的接口默认放行（仍需登录）。
 */
@Target({ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermission {

    /**
     * 权限编码
     */
    String value();
}
