package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.HomeworkAdminBiz;
import com.smart.campus.admin.entity.dto.CourseIdDTO;
import com.smart.campus.admin.entity.dto.SubmitBatchGradeDTO;
import com.smart.campus.admin.entity.dto.SubmitGradeDTO;
import com.smart.campus.admin.entity.dto.SubmitIdDTO;
import com.smart.campus.admin.entity.vo.HomeworkChapterTreeVO;
import com.smart.campus.admin.entity.vo.HomeworkSubmitAdminVO;
import com.smart.campus.admin.entity.vo.PaperSubmitDetailAdminVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.HomeworkSubmitQuery;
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
 * 课后习题批改接口（管理端）
 * 模块前缀 homework：课程课后习题树 / 学生提交情况 / 答卷详情 / 简答题人工批阅。
 * 权限归属课程管理（teachCourse）。
 */
@RestController
@RequiresPermission("teachCourse")
@RequestMapping("/homework")
@Validated
public class HomeworkController extends ABaseController {

    @Resource
    private HomeworkAdminBiz homeworkAdminBiz;

    /**
     * 加载课程章节 / 课时 / 课后习题树
     */
    @PostMapping("loadCourseHomeworkTree")
    public ResponseVo<List<HomeworkChapterTreeVO>> loadCourseHomeworkTree(@RequestBody @Valid CourseIdDTO bean)
            throws BusinessException {
        return getSuccessResponseVo(homeworkAdminBiz.loadCourseHomeworkTree(bean.getCourseId()));
    }

    /**
     * 分页查询课后习题学生提交情况（含未提交学生）
     */
    @PostMapping("loadSubmitList")
    public ResponseVo<PaginationResultVo<HomeworkSubmitAdminVO>> loadSubmitList(@RequestBody HomeworkSubmitQuery query)
            throws BusinessException {
        return getSuccessResponseVo(homeworkAdminBiz.loadSubmitList(query));
    }

    /**
     * 答卷详情（逐题明细）
     */
    @PostMapping("detail")
    public ResponseVo<PaperSubmitDetailAdminVO> detail(@RequestBody @Valid SubmitIdDTO bean) throws BusinessException {
        return getSuccessResponseVo(homeworkAdminBiz.detail(bean.getSubmitId()));
    }

    /**
     * 简答题人工批阅
     */
    @PostMapping("gradeAnswer")
    public ResponseVo<Void> gradeAnswer(@RequestBody @Valid SubmitGradeDTO bean) throws BusinessException {
        homeworkAdminBiz.gradeAnswer(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 一键批阅：一次性提交同一份课后习题答卷的多道简答题批阅结果
     */
    @PostMapping("gradeBatch")
    public ResponseVo<Integer> gradeBatch(@RequestBody @Valid SubmitBatchGradeDTO bean) throws BusinessException {
        return getSuccessResponseVo(homeworkAdminBiz.gradeBatch(bean));
    }
}
