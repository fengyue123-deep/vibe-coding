package com.smart.campus.admin.entity.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 资源目录树节点
 * fileCount 为该目录（含所有子目录）下的文件总数；根节点为全库文件总数。
 */
public class ResourceDirectoryVO {

    /**
     * 目录ID
     */
    private String resourceId;

    /**
     * 上级目录ID
     */
    private String parentId;

    /**
     * 目录名称
     */
    private String resourceName;

    /**
     * 排序权重
     */
    private Integer sortOrder;

    /**
     * 目录下文件数量（含子目录）
     */
    private Integer fileCount = 0;

    /**
     * 子目录
     */
    private List<ResourceDirectoryVO> children = new ArrayList<>();

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public Integer getFileCount() {
        return fileCount;
    }

    public void setFileCount(Integer fileCount) {
        this.fileCount = fileCount;
    }

    public List<ResourceDirectoryVO> getChildren() {
        return children;
    }

    public void setChildren(List<ResourceDirectoryVO> children) {
        this.children = children;
    }
}
