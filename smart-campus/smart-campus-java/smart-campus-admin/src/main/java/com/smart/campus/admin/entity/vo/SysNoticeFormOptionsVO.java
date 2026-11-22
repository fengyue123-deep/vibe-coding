package com.smart.campus.admin.entity.vo;

import java.util.List;

/**
 * 公告表单下拉选项视图对象
 * 发布范围为指定班级 / 指定专业时，供前端选择目标班级或专业。
 */
public class SysNoticeFormOptionsVO {

    /**
     * 班级选项
     */
    private List<ClassOptionVO> classes;

    /**
     * 专业选项
     */
    private List<MajorOptionVO> majors;

    public List<ClassOptionVO> getClasses() {
        return classes;
    }

    public void setClasses(List<ClassOptionVO> classes) {
        this.classes = classes;
    }

    public List<MajorOptionVO> getMajors() {
        return majors;
    }

    public void setMajors(List<MajorOptionVO> majors) {
        this.majors = majors;
    }
}
