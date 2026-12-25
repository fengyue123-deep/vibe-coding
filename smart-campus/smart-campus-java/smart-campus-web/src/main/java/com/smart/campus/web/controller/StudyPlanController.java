package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.StudyPlanWebBiz;
import com.smart.campus.web.entity.dto.StudyPlanAddWebDTO;
import com.smart.campus.web.entity.dto.StudyPlanUpdateCompletedWebDTO;
import com.smart.campus.web.entity.vo.StudyPlanCourseOptionWebVO;
import com.smart.campus.web.entity.vo.StudyPlanWebVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学生端学习计划接口
 * 模块前缀 studyPlan：计划列表 / 可选课程章节 / 新增计划 / 完成状态更新。
 */
@RestController
@RequestMapping("/studyPlan")
@Validated
public class StudyPlanController extends ABaseController {

    @Resource
    private StudyPlanWebBiz studyPlanWebBiz;

    /**
     * 当前学生的学习计划列表（含课程 / 章节名称）
     */
    @GetMapping("loadStudyPlanList")
    public ResponseVo<List<StudyPlanWebVO>> loadStudyPlanList() {
        return getSuccessResponseVo(studyPlanWebBiz.loadPlanList());
    }

    /**
     * 可添加学习计划的课程与章节选项（当前班级已开放课程）
     */
    @GetMapping("loadStudyPlanCourseOptions")
    public ResponseVo<List<StudyPlanCourseOptionWebVO>> loadStudyPlanCourseOptions() {
        return getSuccessResponseVo(studyPlanWebBiz.loadCourseOptions());
    }

    /**
     * 新增学习计划
     */
    @PostMapping("addStudyPlan")
    public ResponseVo<StudyPlanWebVO> addStudyPlan(@RequestBody @Valid StudyPlanAddWebDTO dto)
            throws BusinessException {
        return getSuccessResponseVo(studyPlanWebBiz.addPlan(dto));
    }

    /**
     * 更新学习计划完成状态
     */
    @PostMapping("updateStudyPlanCompleted")
    public ResponseVo<Void> updateStudyPlanCompleted(@RequestBody @Valid StudyPlanUpdateCompletedWebDTO dto)
            throws BusinessException {
        studyPlanWebBiz.updatePlanCompleted(dto);
        return getSuccessResponseVo(null);
    }
}
