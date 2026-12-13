package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.ExamInfoWebBiz;
import com.smart.campus.web.entity.dto.ExamSubmitDTO;
import com.smart.campus.web.entity.vo.ExamInfoWebVO;
import com.smart.campus.web.entity.vo.ExamResultWebVO;
import com.smart.campus.web.entity.vo.ExamTakeWebVO;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 学生端在线考试接口
 * 模块前缀 examInfo：考试列表（当前班级关联的启用考试，状态按开考 / 截止时间计算）。
 */
@RestController
@RequestMapping("/examInfo")
@Validated
public class ExamInfoController extends ABaseController {

    @Resource
    private ExamInfoWebBiz examInfoWebBiz;

    /**
     * 学生在线考试列表
     */
    @GetMapping("loadExamInfoList")
    public ResponseVo<List<ExamInfoWebVO>> loadExamInfoList() {
        return getSuccessResponseVo(examInfoWebBiz.loadExamList());
    }

    /**
     * 进入考试作答（返回题目，不含答案）
     */
    @GetMapping("take")
    public ResponseVo<ExamTakeWebVO> take(@RequestParam("examId") String examId) throws BusinessException {
        return getSuccessResponseVo(examInfoWebBiz.take(examId));
    }

    /**
     * 提交考试作答（客观题自动判分，简答题待人工批阅）
     */
    @PostMapping("submit")
    public ResponseVo<Void> submit(@RequestBody ExamSubmitDTO bean) throws BusinessException {
        examInfoWebBiz.submit(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 查看考试成绩与答卷明细
     */
    @GetMapping("result")
    public ResponseVo<ExamResultWebVO> result(@RequestParam("examId") String examId) throws BusinessException {
        return getSuccessResponseVo(examInfoWebBiz.result(examId));
    }
}
