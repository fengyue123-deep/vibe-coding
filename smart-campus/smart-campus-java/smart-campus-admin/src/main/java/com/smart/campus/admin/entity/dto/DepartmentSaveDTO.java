package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 院系写操作入参（新增 / 修改 / 删除 / 详情共用）
 * 新增与修改共用；departmentId 仅修改 / 删除 / 详情时必填。
 */
public class DepartmentSaveDTO {

    /**
     * 院系ID
     */
    private Long departmentId;

    /**
     * 院系编码
     */
    @NotBlank(message = "院系编码不能为空")
    private String departmentCode;

    /**
     * 院系名称
     */
    @NotBlank(message = "院系名称不能为空")
    private String departmentName;

    /**
     * 负责人
     */
    private String manager;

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

    public Long getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(Long departmentId) {
        this.departmentId = departmentId;
    }

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

    public String getManager() {
        return manager;
    }

    public void setManager(String manager) {
        this.manager = manager;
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
