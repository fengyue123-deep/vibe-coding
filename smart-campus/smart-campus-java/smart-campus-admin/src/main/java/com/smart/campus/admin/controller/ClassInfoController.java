package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.ClassInfoAdminBiz;
import com.smart.campus.admin.entity.dto.ClassInfoSaveDTO;
import com.smart.campus.admin.entity.dto.ClassSortDTO;
import com.smart.campus.admin.entity.vo.ClassInfoVO;
import com.smart.campus.admin.entity.vo.ClassOptionVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.ClassInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * 班级管理接口
 * 模块前缀 classInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail / getXxxOptions）。
 */
@RestController
@RequiresPermission("baseClass")
@RequestMapping("/classInfo")
@Validated
public class ClassInfoController extends ABaseController {

    @Resource
    private ClassInfoAdminBiz classInfoAdminBiz;

    /**
     * 分页查询班级列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<ClassInfoVO>> loadDataList(@RequestBody ClassInfoQuery query) {
        return getSuccessResponseVo(classInfoAdminBiz.loadDataList(query));
    }

    /**
     * 新增班级
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid ClassInfoSaveDTO bean) throws BusinessException {
        classInfoAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改班级
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid ClassInfoSaveDTO bean) throws BusinessException {
        classInfoAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除班级
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody ClassInfoSaveDTO bean) throws BusinessException {
        classInfoAdminBiz.delete(bean.getClassId());
        return getSuccessResponseVo(null);
    }

    /**
     * 班级详情
     */
    @PostMapping("detail")
    public ResponseVo<ClassInfoVO> detail(@RequestBody ClassInfoSaveDTO bean) {
        return getSuccessResponseVo(classInfoAdminBiz.detail(bean.getClassId()));
    }

    /**
     * 拖拽排序（按传入顺序从 1 递增重写）
     */
    @PostMapping("saveSort")
    public ResponseVo<Void> saveSort(@RequestBody ClassSortDTO bean) {
        classInfoAdminBiz.saveSort(bean.getClassIds());
        return getSuccessResponseVo(null);
    }

    /**
     * 专业下拉选项（可按院系过滤）
     */
    @GetMapping("getMajorOptions")
    public ResponseVo<List<ClassOptionVO>> getMajorOptions(@RequestParam(value = "departmentId", required = false) Long departmentId) {
        return getSuccessResponseVo(classInfoAdminBiz.getMajorOptions(departmentId));
    }

    /**
     * 班级下拉选项（供学生 / 教师表单复用）
     */
    @GetMapping("getClassOptions")
    public ResponseVo<List<ClassOptionVO>> getClassOptions() {
        return getSuccessResponseVo(classInfoAdminBiz.getClassOptions());
    }

    /**
     * 班主任下拉选项
     */
    @GetMapping("getTeacherOptions")
    public ResponseVo<List<ClassOptionVO>> getTeacherOptions() {
        return getSuccessResponseVo(classInfoAdminBiz.getTeacherOptions());
    }

    /**
     * 班长下拉选项
     */
    @GetMapping("getStudentOptions")
    public ResponseVo<List<ClassOptionVO>> getStudentOptions() {
        return getSuccessResponseVo(classInfoAdminBiz.getStudentOptions());
    }
}
