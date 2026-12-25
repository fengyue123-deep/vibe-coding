package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.HomeworkWebBiz;
import com.smart.campus.web.entity.dto.HomeworkSubmitDTO;
import com.smart.campus.web.entity.vo.HomeworkResultWebVO;
import com.smart.campus.web.entity.vo.HomeworkTakeWebVO;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生端课后习题接口
 * 模块前缀 homework：课程学习中的课后习题作答 / 提交 / 结果查看。
 */
@RestController
@RequestMapping("/homework")
@Validated
public class HomeworkController extends ABaseController {

    @Resource
    private HomeworkWebBiz homeworkWebBiz;

    /**
     * 进入课后习题作答（返回题目，不含答案）
     * redo=true 表示重做，忽略历史提交状态
     */
    @GetMapping("take")
    public ResponseVo<HomeworkTakeWebVO> take(@RequestParam("courseResourceId") String courseResourceId,
                                              @RequestParam(value = "redo", required = false,
                                                      defaultValue = "false") boolean redo)
            throws BusinessException {
        return getSuccessResponseVo(homeworkWebBiz.take(courseResourceId, redo));
    }

    /**
     * 提交课后习题作答（客观题自动判分，简答题待人工批阅）
     */
    @PostMapping("submit")
    public ResponseVo<Void> submit(@RequestBody HomeworkSubmitDTO bean) throws BusinessException {
        homeworkWebBiz.submit(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 查看课后习题结果与答卷明细
     */
    @GetMapping("result")
    public ResponseVo<HomeworkResultWebVO> result(@RequestParam("courseResourceId") String courseResourceId)
            throws BusinessException {
        return getSuccessResponseVo(homeworkWebBiz.result(courseResourceId));
    }
}
