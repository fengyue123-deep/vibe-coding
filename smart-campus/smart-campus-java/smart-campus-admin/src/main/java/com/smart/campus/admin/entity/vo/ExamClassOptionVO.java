package com.smart.campus.admin.entity.vo;

/**
 * 参考班级下拉选项视图对象
 * 供考试表单选择参考班级使用。
 */
public class ExamClassOptionVO {

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 班级名称
     */
    private String className;

    public ExamClassOptionVO() {
    }

    public ExamClassOptionVO(Long classId, String className) {
        this.classId = classId;
        this.className = className;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }
}
