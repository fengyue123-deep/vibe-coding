package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.MajorAdminBiz;
import com.smart.campus.admin.entity.dto.MajorSaveDTO;
import com.smart.campus.admin.entity.dto.MajorSortDTO;
import com.smart.campus.admin.entity.vo.MajorVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.MajorQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 专业管理接口
 * 模块前缀 majorInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail）。
 */
@RestController
@RequiresPermission("baseMajor")
@RequestMapping("/majorInfo")
@Validated
public class MajorInfoController extends ABaseController {

    @Resource
    private MajorAdminBiz majorAdminBiz;

    /**
     * 分页查询专业列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<MajorVO>> loadDataList(@RequestBody MajorQuery query) {
        return getSuccessResponseVo(majorAdminBiz.loadDataList(query));
    }

    /**
     * 新增专业
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid MajorSaveDTO bean) throws BusinessException {
        majorAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改专业
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid MajorSaveDTO bean) throws BusinessException {
        majorAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除专业
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody MajorSaveDTO bean) {
        majorAdminBiz.delete(bean.getMajorId());
        return getSuccessResponseVo(null);
    }

    /**
     * 专业详情
     */
    @PostMapping("detail")
    public ResponseVo<MajorVO> detail(@RequestBody MajorSaveDTO bean) {
        return getSuccessResponseVo(majorAdminBiz.detail(bean.getMajorId()));
    }

    /**
     * 拖拽排序（按传入顺序从 1 递增重写）
     */
    @PostMapping("saveSort")
    public ResponseVo<Void> saveSort(@RequestBody MajorSortDTO bean) {
        majorAdminBiz.saveSort(bean.getMajorIds());
        return getSuccessResponseVo(null);
    }
}
