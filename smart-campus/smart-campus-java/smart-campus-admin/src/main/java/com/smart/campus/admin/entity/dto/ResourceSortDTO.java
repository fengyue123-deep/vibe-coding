package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 目录同级排序入参
 * resourceIds 为同一上级目录下的目录ID，按拖拽后的顺序排列。
 */
public class ResourceSortDTO {

    /**
     * 上级目录ID，空或 "0" 表示根目录
     */
    private String parentId;

    /**
     * 排序后的目录ID集合
     */
    @NotEmpty(message = "排序数据不能为空")
    private List<String> resourceIds;

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public List<String> getResourceIds() {
        return resourceIds;
    }

    public void setResourceIds(List<String> resourceIds) {
        this.resourceIds = resourceIds;
    }
}
