package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.ExamInfoAdminBiz;
import com.smart.campus.admin.entity.dto.ExamIdDTO;
import com.smart.campus.admin.entity.dto.ExamSaveDTO;
import com.smart.campus.admin.entity.dto.ExamStatusDTO;
import com.smart.campus.admin.entity.vo.ExamFormOptionsVO;
import com.smart.campus.admin.entity.vo.ExamInfoVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.ExamInfoQuery;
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
 * 考试管理接口
 * 模块前缀 examInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail / getXxxOptions）。
 */
@RestController
@RequiresPermission("teachExam")
@RequestMapping("/examInfo")
@Validated
public class ExamInfoController extends ABaseController {

    @Resource
    private ExamInfoAdminBiz examInfoAdminBiz;

    /**
     * 分页查询考试列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<ExamInfoVO>> loadDataList(@RequestBody ExamInfoQuery query) {
        return getSuccessResponseVo(examInfoAdminBiz.loadDataList(query));
    }

    /**
     * 新增考试
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid ExamSaveDTO bean) throws BusinessException {
        examInfoAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改考试
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid ExamSaveDTO bean) throws BusinessException {
        examInfoAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除考试
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody @Valid ExamIdDTO bean) throws BusinessException {
        examInfoAdminBiz.delete(bean.getExamId());
        return getSuccessResponseVo(null);
    }

    /**
     * 修改考试状态（列表内启用 / 停用）
     */
    @PostMapping("updateStatus")
    public ResponseVo<Void> updateStatus(@RequestBody @Valid ExamStatusDTO bean) throws BusinessException {
        examInfoAdminBiz.updateStatus(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 考试详情
     */
    @PostMapping("detail")
    public ResponseVo<ExamInfoVO> detail(@RequestBody @Valid ExamIdDTO bean) throws BusinessException {
        return getSuccessResponseVo(examInfoAdminBiz.detail(bean.getExamId()));
    }

    /**
     * 考试表单下拉选项（考试试卷 / 所属课程 / 参考班级）
     */
    @GetMapping("getExamFormOptions")
    public ResponseVo<ExamFormOptionsVO> getExamFormOptions() {
        return getSuccessResponseVo(examInfoAdminBiz.getExamFormOptions());
    }
}
