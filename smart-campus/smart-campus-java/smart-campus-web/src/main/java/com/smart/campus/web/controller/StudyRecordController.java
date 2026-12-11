package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.StudyRecordWebBiz;
import com.smart.campus.web.entity.dto.StudyReportWebDTO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 学生学习记录接口
 * 模块前缀 studyRecord：学习行为上报（写入 Redis 队列，定时批量落库）。
 */
@RestController
@RequestMapping("/studyRecord")
@Validated
public class StudyRecordController extends ABaseController {

    @Resource
    private StudyRecordWebBiz studyRecordWebBiz;

    /**
     * 上报学习行为（观看视频等），静默接口，失败由前端忽略
     */
    @PostMapping("report")
    public ResponseVo<Boolean> report(@RequestBody @Valid StudyReportWebDTO dto, HttpServletRequest request)
            throws BusinessException {
        studyRecordWebBiz.report(dto, resolveClientIp(request));
        return getSuccessResponseVo(Boolean.TRUE);
    }

    /**
     * 解析客户端IP：优先代理头，其次远端地址
     */
    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(forwarded)) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }
}
