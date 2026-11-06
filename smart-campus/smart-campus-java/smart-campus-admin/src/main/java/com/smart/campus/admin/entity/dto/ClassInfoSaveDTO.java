package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 班级写操作入参（新增 / 修改 / 删除 / 详情共用）
 * 新增与修改共用；classId 仅修改 / 删除 / 详情时必填。
 */
public class ClassInfoSaveDTO {

    /**
     * 班级ID
     */
    private Long classId;

    /**
     * 班级编码
     */
    @NotBlank(message = "班级编码不能为空")
    private String classCode;

    /**
     * 班级名称
     */
    @NotBlank(message = "班级名称不能为空")
    private String className;

    /**
     * 所属专业ID
     */
    @NotNull(message = "所属专业不能为空")
    private Long majorId;

    /**
     * 所属院系ID
     */
    @NotNull(message = "所属院系不能为空")
    private Long departmentId;

    /**
     * 年级，如 2023
     */
    @NotBlank(message = "年级不能为空")
    private String grade;

    /**
     * 班主任（sys_user.user_id，角色=教师）
     */
    private Long headTeacherId;

    /**
     * 班长（sys_user.user_id，角色=学生）
     */
    private Long monitorId;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 备注
     */
    private String remark;

    /**
     * 状态：1正常 0停用
     */
    private Integer status;

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getClassCode() {
        return classCode;
    }

    public void setClassCode(String classCode) {
        this.classCode = classCode;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public Long getHeadTeacherId() {
        return headTeacherId;
    }

    public void setHeadTeacherId(Long headTeacherId) {
        this.headTeacherId = headTeacherId;
    }

    public Long getMonitorId() {
        return monitorId;
    }

    public void setMonitorId(Long monitorId) {
        this.monitorId = monitorId;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
