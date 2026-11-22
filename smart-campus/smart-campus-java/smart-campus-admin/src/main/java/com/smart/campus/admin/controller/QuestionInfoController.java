package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.QuestionInfoAdminBiz;
import com.smart.campus.admin.entity.dto.QuestionIdsDTO;
import com.smart.campus.admin.entity.dto.QuestionSaveDTO;
import com.smart.campus.admin.entity.vo.QuestionInfoVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.QuestionInfoQuery;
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

import java.util.List;

/**
 * 习题管理接口
 * 模块前缀 questionInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail）。
 */
@RestController
@RequiresPermission("teachExercise")
@RequestMapping("/questionInfo")
@Validated
public class QuestionInfoController extends ABaseController {

    @Resource
    private QuestionInfoAdminBiz questionInfoAdminBiz;

    /**
     * 分页查询题目列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<QuestionInfoVO>> loadDataList(@RequestBody QuestionInfoQuery query) {
        return getSuccessResponseVo(questionInfoAdminBiz.loadDataList(query));
    }

    /**
     * 新增题目
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid QuestionSaveDTO bean) throws BusinessException {
        questionInfoAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改题目
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid QuestionSaveDTO bean) throws BusinessException {
        questionInfoAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除题目
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody QuestionSaveDTO bean) throws BusinessException {
        questionInfoAdminBiz.delete(bean.getQuestionId());
        return getSuccessResponseVo(null);
    }

    /**
     * 题目详情（含选项）
     */
    @PostMapping("detail")
    public ResponseVo<QuestionInfoVO> detail(@RequestBody QuestionSaveDTO bean) throws BusinessException {
        return getSuccessResponseVo(questionInfoAdminBiz.detail(bean.getQuestionId()));
    }

    /**
     * 批量题目详情（含选项），供试卷组卷选题使用
     */
    @PostMapping("detailList")
    public ResponseVo<List<QuestionInfoVO>> detailList(@RequestBody QuestionIdsDTO bean) throws BusinessException {
        return getSuccessResponseVo(questionInfoAdminBiz.detailList(bean.getQuestionIds()));
    }
}
