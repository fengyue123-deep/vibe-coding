package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.PaperSubmitAdminBiz;
import com.smart.campus.admin.entity.dto.SubmitBatchGradeDTO;
import com.smart.campus.admin.entity.dto.SubmitGradeDTO;
import com.smart.campus.admin.entity.dto.SubmitIdDTO;
import com.smart.campus.admin.entity.vo.PaperSubmitAdminVO;
import com.smart.campus.admin.entity.vo.PaperSubmitDetailAdminVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 考试批阅接口
 * 模块前缀 paperSubmit：考试提交列表 / 答卷详情 / 简答题人工批阅。
 * 权限归属考试管理（teachExam）。
 */
@RestController
@RequiresPermission("teachExam")
@RequestMapping("/paperSubmit")
@Validated
public class PaperSubmitController extends ABaseController {

    @Resource
    private PaperSubmitAdminBiz paperSubmitAdminBiz;

    /**
     * 分页查询考试提交列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<PaperSubmitAdminVO>> loadDataList(@RequestBody PaperSubmitQuery query) {
        return getSuccessResponseVo(paperSubmitAdminBiz.loadDataList(query));
    }

    /**
     * 答卷详情（逐题明细）
     */
    @PostMapping("detail")
    public ResponseVo<PaperSubmitDetailAdminVO> detail(@RequestBody @Valid SubmitIdDTO bean) throws BusinessException {
        return getSuccessResponseVo(paperSubmitAdminBiz.detail(bean.getSubmitId()));
    }

    /**
     * 简答题人工批阅
     */
    @PostMapping("gradeAnswer")
    public ResponseVo<Void> gradeAnswer(@RequestBody @Valid SubmitGradeDTO bean) throws BusinessException {
        paperSubmitAdminBiz.gradeAnswer(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 一键批阅：一次性提交同一份考试答卷的多道简答题批阅结果
     */
    @PostMapping("gradeBatch")
    public ResponseVo<Integer> gradeBatch(@RequestBody @Valid SubmitBatchGradeDTO bean) throws BusinessException {
        return getSuccessResponseVo(paperSubmitAdminBiz.gradeBatch(bean.getSubmitId(), bean.getAnswers()));
    }
}
