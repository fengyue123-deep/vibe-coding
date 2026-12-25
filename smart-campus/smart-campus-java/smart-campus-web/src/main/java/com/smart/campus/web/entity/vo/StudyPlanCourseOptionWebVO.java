package com.smart.campus.web.entity.vo;

import java.util.List;

/**
 * 学习计划可选课程视图对象（含章节列表）
 */
public class StudyPlanCourseOptionWebVO {

    /**
     * 课程ID
     */
    private String courseId;

    /**
     * 课程名称
     */
    private String courseName;

    /**
     * 章节列表
     */
    private List<StudyPlanChapterOptionWebVO> chapters;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public List<StudyPlanChapterOptionWebVO> getChapters() {
        return chapters;
    }

    public void setChapters(List<StudyPlanChapterOptionWebVO> chapters) {
        this.chapters = chapters;
    }
}
