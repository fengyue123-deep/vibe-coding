package com.smart.campus.admin.entity.vo;

import java.util.List;

/**
 * 考试表单下拉选项集合
 * 聚合考试试卷 / 所属课程 / 参考班级三个下拉，供考试新增 / 编辑 / 列表筛选复用。
 */
public class ExamFormOptionsVO {

    /**
     * 考试试卷下拉（仅考试类型且启用）
     */
    private List<PaperOptionVO> papers;

    /**
     * 所属课程下拉（仅启用课程）
     */
    private List<CourseOptionVO> courses;

    /**
     * 参考班级下拉（仅启用班级）
     */
    private List<ExamClassOptionVO> classes;

    public List<PaperOptionVO> getPapers() {
        return papers;
    }

    public void setPapers(List<PaperOptionVO> papers) {
        this.papers = papers;
    }

    public List<CourseOptionVO> getCourses() {
        return courses;
    }

    public void setCourses(List<CourseOptionVO> courses) {
        this.courses = courses;
    }

    public List<ExamClassOptionVO> getClasses() {
        return classes;
    }

    public void setClasses(List<ExamClassOptionVO> classes) {
        this.classes = classes;
    }
}
