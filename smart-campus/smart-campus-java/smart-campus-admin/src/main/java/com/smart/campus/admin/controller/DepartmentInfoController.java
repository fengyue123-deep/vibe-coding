package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.DepartmentAdminBiz;
import com.smart.campus.admin.entity.dto.DepartmentSaveDTO;
import com.smart.campus.admin.entity.dto.DepartmentSortDTO;
import com.smart.campus.admin.entity.vo.DepartmentVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.DepartmentQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 院系管理接口
 * 模块前缀 departmentInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail / getXxxOptions）。
 */
@RestController
@RequiresPermission("baseDepartment")
@RequestMapping("/departmentInfo")
@Validated
public class DepartmentInfoController extends ABaseController {

    @Resource
    private DepartmentAdminBiz departmentAdminBiz;

    /**
     * 分页查询院系列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<DepartmentVO>> loadDataList(@RequestBody DepartmentQuery query) {
        return getSuccessResponseVo(departmentAdminBiz.loadDataList(query));
    }

    /**
     * 新增院系
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid DepartmentSaveDTO bean) throws BusinessException {
        departmentAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改院系
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid DepartmentSaveDTO bean) throws BusinessException {
        departmentAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除院系
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody DepartmentSaveDTO bean) {
        departmentAdminBiz.delete(bean.getDepartmentId());
        return getSuccessResponseVo(null);
    }

    /**
     * 院系详情
     */
    @PostMapping("detail")
    public ResponseVo<DepartmentVO> detail(@RequestBody DepartmentSaveDTO bean) {
        return getSuccessResponseVo(departmentAdminBiz.detail(bean.getDepartmentId()));
    }

    /**
     * 启用院系下拉选项
     */
    @GetMapping("getDepartmentOptions")
    public ResponseVo<List<DepartmentVO>> getDepartmentOptions() {
        return getSuccessResponseVo(departmentAdminBiz.getDepartmentOptions());
    }

    /**
     * 拖拽排序（按传入顺序从 1 递增重写）
     */
    @PostMapping("saveSort")
    public ResponseVo<Void> saveSort(@RequestBody DepartmentSortDTO bean) {
        departmentAdminBiz.saveSort(bean.getDepartmentIds());
        return getSuccessResponseVo(null);
    }
}
