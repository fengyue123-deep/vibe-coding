package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.CourseArrangementAdminBiz;
import com.smart.campus.admin.biz.CourseInfoAdminBiz;
import com.smart.campus.admin.entity.dto.ChapterIdDTO;
import com.smart.campus.admin.entity.dto.CourseArrangementSaveDTO;
import com.smart.campus.admin.entity.dto.CourseIdDTO;
import com.smart.campus.admin.entity.dto.CourseSaveDTO;
import com.smart.campus.admin.entity.dto.CourseStatusDTO;
import com.smart.campus.admin.entity.dto.LessonIdDTO;
import com.smart.campus.admin.entity.vo.CourseChapterVO;
import com.smart.campus.admin.entity.vo.CourseInfoVO;
import com.smart.campus.admin.entity.vo.CourseLessonVO;
import com.smart.campus.admin.entity.vo.CourseResourceVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.CourseInfoQuery;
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
 * 课程管理接口
 * 模块前缀 courseInfo，覆盖课程主体维护与课程编排（章节 → 课时 → 课时资源）。
 */
@RestController
@RequiresPermission("teachCourse")
@RequestMapping("/courseInfo")
@Validated
public class CourseInfoController extends ABaseController {

    @Resource
    private CourseInfoAdminBiz courseInfoAdminBiz;

    @Resource
    private CourseArrangementAdminBiz courseArrangementAdminBiz;

    /**
     * 分页查询课程列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<CourseInfoVO>> loadDataList(@RequestBody CourseInfoQuery query) {
        return getSuccessResponseVo(courseInfoAdminBiz.loadDataList(query));
    }

    /**
     * 课程详情
     */
    @PostMapping("detail")
    public ResponseVo<CourseInfoVO> detail(@RequestBody @Valid CourseIdDTO bean) throws BusinessException {
        return getSuccessResponseVo(courseInfoAdminBiz.detail(bean.getCourseId()));
    }

    /**
     * 新增课程
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid CourseSaveDTO bean) throws BusinessException {
        courseInfoAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改课程
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid CourseSaveDTO bean) throws BusinessException {
        courseInfoAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改课程状态（列表内启用 / 停用）
     */
    @PostMapping("updateStatus")
    public ResponseVo<Void> updateStatus(@RequestBody @Valid CourseStatusDTO bean) throws BusinessException {
        courseInfoAdminBiz.updateStatus(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除课程（级联清理章节 / 课时 / 资源 / 班级关联）
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody @Valid CourseIdDTO bean) throws BusinessException {
        courseInfoAdminBiz.delete(bean.getCourseId());
        return getSuccessResponseVo(null);
    }

    /**
     * 课程编排整体保存
     */
    @PostMapping("saveArrangement")
    public ResponseVo<Void> saveArrangement(@RequestBody @Valid CourseArrangementSaveDTO bean) throws BusinessException {
        courseArrangementAdminBiz.saveArrangement(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 加载课程章节列表
     */
    @PostMapping("loadChapterList")
    public ResponseVo<List<CourseChapterVO>> loadChapterList(@RequestBody @Valid CourseIdDTO bean) throws BusinessException {
        return getSuccessResponseVo(courseArrangementAdminBiz.loadChapterList(bean.getCourseId()));
    }

    /**
     * 加载章节下的课时列表
     */
    @PostMapping("loadLessonList")
    public ResponseVo<List<CourseLessonVO>> loadLessonList(@RequestBody @Valid ChapterIdDTO bean) {
        return getSuccessResponseVo(courseArrangementAdminBiz.loadLessonList(bean.getChapterId()));
    }

    /**
     * 加载课时关联的资源列表
     */
    @PostMapping("loadLessonResourceList")
    public ResponseVo<List<CourseResourceVO>> loadLessonResourceList(@RequestBody @Valid LessonIdDTO bean) {
        return getSuccessResponseVo(courseArrangementAdminBiz.loadLessonResourceList(bean.getLessonId()));
    }
}
