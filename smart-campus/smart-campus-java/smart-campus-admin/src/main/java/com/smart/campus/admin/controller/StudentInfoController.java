package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.StudentAdminBiz;
import com.smart.campus.admin.entity.dto.StudentSaveDTO;
import com.smart.campus.admin.entity.vo.StudentVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.StudentQuery;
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
 * 学生管理接口
 * 模块前缀 studentInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail）。
 */
@RestController
@RequiresPermission("baseStudent")
@RequestMapping("/studentInfo")
@Validated
public class StudentInfoController extends ABaseController {

    @Resource
    private StudentAdminBiz studentAdminBiz;

    /**
     * 分页查询学生列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<StudentVO>> loadDataList(@RequestBody StudentQuery query) {
        return getSuccessResponseVo(studentAdminBiz.loadDataList(query));
    }

    /**
     * 新增学生
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid StudentSaveDTO bean) throws BusinessException {
        studentAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改学生
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid StudentSaveDTO bean) throws BusinessException {
        studentAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除学生
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody StudentSaveDTO bean) {
        studentAdminBiz.delete(bean.getUserId());
        return getSuccessResponseVo(null);
    }

    /**
     * 学生详情
     */
    @PostMapping("detail")
    public ResponseVo<StudentVO> detail(@RequestBody StudentSaveDTO bean) {
        return getSuccessResponseVo(studentAdminBiz.detail(bean.getUserId()));
    }
}
