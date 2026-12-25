package com.smart.campus.entity.query;

/**
 * 课后习题批改查询对象（管理端）
 * 按课后习题资源维度筛出课程班级下所有学生的提交情况，含未提交学生。
 */
public class HomeworkSubmitQuery extends BaseParam {

    /**
     * 课后习题资源ID（course_resource.id，resource_type=3）
     */
    private String courseResourceId;

    /**
     * 提交状态：0未提交 1待批阅 2批阅完成（为空表示全部）
     */
    private Integer status;

    /**
     * 学生姓名模糊匹配
     */
    private String studentNameFuzzy;

    public String getCourseResourceId() {
        return courseResourceId;
    }

    public void setCourseResourceId(String courseResourceId) {
        this.courseResourceId = courseResourceId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStudentNameFuzzy() {
        return studentNameFuzzy;
    }

    public void setStudentNameFuzzy(String studentNameFuzzy) {
        this.studentNameFuzzy = studentNameFuzzy;
    }
}
