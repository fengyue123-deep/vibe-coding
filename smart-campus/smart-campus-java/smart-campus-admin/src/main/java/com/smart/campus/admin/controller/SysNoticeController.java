package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.SysNoticeAdminBiz;
import com.smart.campus.admin.entity.dto.SysNoticeIdDTO;
import com.smart.campus.admin.entity.dto.SysNoticeSaveDTO;
import com.smart.campus.admin.entity.dto.SysNoticeStatusDTO;
import com.smart.campus.admin.entity.vo.SysNoticeFormOptionsVO;
import com.smart.campus.admin.entity.vo.SysNoticeVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.SysNoticeQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统管理 - 公告管理接口
 * 模块前缀 sysNotice，动作遵循项目通用动词（loadDataList / add / update / delete / detail）。
 */
@RestController
@RequiresPermission("systemAnnouncement")
@RequestMapping("/sysNotice")
@Validated
public class SysNoticeController extends ABaseController {

    @Resource
    private SysNoticeAdminBiz sysNoticeAdminBiz;

    /**
     * 分页查询公告列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<SysNoticeVO>> loadDataList(@RequestBody SysNoticeQuery query) {
        return getSuccessResponseVo(sysNoticeAdminBiz.loadDataList(query));
    }

    /**
     * 新增公告
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid SysNoticeSaveDTO bean) throws BusinessException {
        sysNoticeAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改公告
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid SysNoticeSaveDTO bean) throws BusinessException {
        sysNoticeAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除公告
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody @Valid SysNoticeIdDTO bean) throws BusinessException {
        sysNoticeAdminBiz.delete(bean.getNoticeId());
        return getSuccessResponseVo(null);
    }

    /**
     * 发布 / 撤回公告
     */
    @PostMapping("updateStatus")
    public ResponseVo<Void> updateStatus(@RequestBody @Valid SysNoticeStatusDTO bean) throws BusinessException {
        sysNoticeAdminBiz.updateStatus(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 公告详情
     */
    @PostMapping("detail")
    public ResponseVo<SysNoticeVO> detail(@RequestBody @Valid SysNoticeIdDTO bean) throws BusinessException {
        return getSuccessResponseVo(sysNoticeAdminBiz.detail(bean.getNoticeId()));
    }

    /**
     * 公告表单下拉选项（班级 / 专业）
     */
    @GetMapping("getNoticeFormOptions")
    public ResponseVo<SysNoticeFormOptionsVO> getNoticeFormOptions() {
        return getSuccessResponseVo(sysNoticeAdminBiz.getNoticeFormOptions());
    }
}
