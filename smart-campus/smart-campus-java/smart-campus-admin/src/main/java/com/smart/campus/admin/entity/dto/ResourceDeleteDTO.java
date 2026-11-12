package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * 资源 / 目录删除入参
 */
public class ResourceDeleteDTO {

    /**
     * 资源ID
     */
    @NotBlank(message = "资源ID不能为空")
    private String resourceId;

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }
}
