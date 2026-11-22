package com.smart.campus.admin.controller;

import com.smart.campus.admin.annotation.RequiresPermission;
import com.smart.campus.admin.biz.TeacherAdminBiz;
import com.smart.campus.admin.entity.dto.TeacherSaveDTO;
import com.smart.campus.admin.entity.vo.TeacherVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.TeacherQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

/**
 * 教师管理接口
 * 模块前缀 teacherInfo，动作遵循项目通用动词（loadDataList / add / update / delete / detail）。
 */
@RestController
@RequiresPermission("baseTeacher")
@RequestMapping("/teacherInfo")
@Validated
public class TeacherInfoController extends ABaseController {

    @Resource
    private TeacherAdminBiz teacherAdminBiz;

    /**
     * 分页查询教师列表
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<TeacherVO>> loadDataList(@RequestBody TeacherQuery query) {
        return getSuccessResponseVo(teacherAdminBiz.loadDataList(query));
    }

    /**
     * 新增教师
     */
    @PostMapping("add")
    public ResponseVo<Void> add(@RequestBody @Valid TeacherSaveDTO bean) throws BusinessException {
        teacherAdminBiz.add(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改教师
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid TeacherSaveDTO bean) throws BusinessException {
        teacherAdminBiz.update(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除教师
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody TeacherSaveDTO bean) {
        teacherAdminBiz.delete(bean.getUserId());
        return getSuccessResponseVo(null);
    }

    /**
     * 教师详情
     */
    @PostMapping("detail")
    public ResponseVo<TeacherVO> detail(@RequestBody TeacherSaveDTO bean) {
        return getSuccessResponseVo(teacherAdminBiz.detail(bean.getUserId()));
    }
}
