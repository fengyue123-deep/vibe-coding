package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.web.biz.StudyAnalysisWebBiz;
import com.smart.campus.web.entity.vo.StudyAnalysisWebVO;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生端学习分析接口
 * 模块前缀 studyAnalysis：聚合当前学生的课程学习进度、学习时长趋势、考试成绩与学习偏好。
 */
@RestController
@RequestMapping("/studyAnalysis")
@Validated
public class StudyAnalysisController extends ABaseController {

    @Resource
    private StudyAnalysisWebBiz studyAnalysisWebBiz;

    /**
     * 获取当前学生的学习分析数据
     */
    @GetMapping("getStudyAnalysis")
    public ResponseVo<StudyAnalysisWebVO> getStudyAnalysis() {
        return getSuccessResponseVo(studyAnalysisWebBiz.getStudyAnalysis());
    }
}
