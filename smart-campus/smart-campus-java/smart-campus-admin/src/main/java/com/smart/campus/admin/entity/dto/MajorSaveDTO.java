package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 专业写操作入参（新增 / 修改 / 删除 / 详情共用）
 * 新增与修改共用；majorId 仅修改 / 删除 / 详情时必填。
 */
public class MajorSaveDTO {

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业编码
     */
    @NotBlank(message = "专业编码不能为空")
    private String majorCode;

    /**
     * 专业名称
     */
    @NotBlank(message = "专业名称不能为空")
    private String majorName;

    /**
     * 所属院系ID
     */
    @NotNull(message = "所属院系不能为空")
    private Long departmentId;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态：1正常 0停用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public String getMajorCode() {
        return majorCode;
    }

    public void setMajorCode(String majorCode) {
        this.majorCode = majorCode;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
