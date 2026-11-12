package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 批量转移资源文件入参
 */
public class ResourceTransferDTO {

    /**
     * 待转移的文件ID集合
     */
    @NotEmpty(message = "请先勾选需要转移的文件")
    private List<String> resourceIds;

    /**
     * 目标目录ID，空或 "0" 表示根目录
     */
    private String targetParentId;

    public List<String> getResourceIds() {
        return resourceIds;
    }

    public void setResourceIds(List<String> resourceIds) {
        this.resourceIds = resourceIds;
    }

    public String getTargetParentId() {
        return targetParentId;
    }

    public void setTargetParentId(String targetParentId) {
        this.targetParentId = targetParentId;
    }
}
