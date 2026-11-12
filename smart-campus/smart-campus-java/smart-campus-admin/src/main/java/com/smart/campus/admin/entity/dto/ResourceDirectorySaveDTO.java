package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 资源目录新增 / 修改入参
 * resourceId 仅修改时必填；parentId 为空或 "0" 表示位于根目录。
 */
public class ResourceDirectorySaveDTO {

    /**
     * 目录ID
     */
    private String resourceId;

    /**
     * 目录名称
     */
    @NotBlank(message = "目录名称不能为空")
    private String resourceName;

    /**
     * 上级目录ID，空或 "0" 表示根目录
     */
    private String parentId;

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }
}
