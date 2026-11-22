package com.smart.campus.admin.interceptor;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.AdminMenuBiz;
import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Set;

/**
 * 管理端接口权限拦截器
 * 读取 Controller / 方法上的 {@link RequiresPermission}，按当前登录用户角色校验菜单授权；
 * 未标注注解的接口默认放行（登录态仍由 AdminLoginInterceptor 校验）。
 */
@Component
public class AdminPermissionInterceptor implements HandlerInterceptor {

    /**
     * 跨模块下拉参照数据接口：仅校验登录态，不做菜单权限校验。
     * 这些接口只返回 id / 名称，被多个业务页面共用（如班级页依赖院系、专业下拉）；
     * 若按所属模块做菜单权限，会导致有班级权限的教师取不到院系下拉而报无权限。
     */
    private static final Set<String> SHARED_OPTION_METHODS = Set.of(
            "getDepartmentOptions",
            "getMajorOptions",
            "getClassOptions",
            "getTeacherOptions",
            "getStudentOptions",
            "getExamFormOptions",
            "getNoticeFormOptions"
    );

    @Resource
    private AdminMenuBiz adminMenuBiz;

    @Resource
    private SysUserService sysUserService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        // 下拉参照数据仅需登录，不校验菜单权限
        if (SHARED_OPTION_METHODS.contains(handlerMethod.getMethod().getName())) {
            return true;
        }
        RequiresPermission annotation = handlerMethod.getMethodAnnotation(RequiresPermission.class);
        if (annotation == null) {
            annotation = handlerMethod.getBeanType().getAnnotation(RequiresPermission.class);
        }
        if (annotation == null || !StringUtils.hasText(annotation.value())) {
            return true;
        }

        Long userId = AdminLoginContext.getUserId();
        SysUser user = userId == null ? null : sysUserService.getByUserId(userId);
        if (user == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_401.getCode(), "登录已过期，请重新登录");
        }
        if (!adminMenuBiz.hasPermission(user.getRoleType(), annotation.value())) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权访问该功能");
        }
        return true;
    }
}
