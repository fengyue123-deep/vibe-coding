package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.DashboardAdminBiz;
import com.smart.campus.admin.entity.vo.DashboardVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端数据看板接口
 * 模块前缀 dashboard：聚合基础数据 / 教学业务统计、近 7 天学习活跃度、待办事项与最新公告。
 */
@RestController
@RequiresPermission("homeDashboard")
@RequestMapping("/dashboard")
@Validated
public class DashboardController extends ABaseController {

    @Resource
    private DashboardAdminBiz dashboardAdminBiz;

    /**
     * 获取数据看板聚合数据
     */
    @GetMapping("getDashboardData")
    public ResponseVo<DashboardVO> getDashboardData() {
        return getSuccessResponseVo(dashboardAdminBiz.getDashboardData());
    }
}
