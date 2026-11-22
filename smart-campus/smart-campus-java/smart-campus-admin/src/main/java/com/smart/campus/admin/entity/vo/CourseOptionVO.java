package com.smart.campus.admin.entity.vo;

/**
 * 课程下拉选项视图对象
 * 供考试表单选择所属课程使用。
 */
public class CourseOptionVO {

    /**
     * 课程ID
     */
    private String courseId;

    /**
     * 课程名称
     */
    private String courseName;

    public CourseOptionVO() {
    }

    public CourseOptionVO(String courseId, String courseName) {
        this.courseId = courseId;
        this.courseName = courseName;
    }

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
}
