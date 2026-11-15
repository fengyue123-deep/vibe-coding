package com.smart.campus.admin.entity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 创建分片上传任务入参
 */
public class ResourceUploadCreateDTO {

    /**
     * 上传目录ID，空或 0 表示根目录
     */
    private String parentId;

    /**
     * 资源类型:1视频 2图片 3文档 4压缩包 5其他
     */
    private Integer resourceType;

    /**
     * 待上传文件元信息
     */
    @NotEmpty(message = "请选择需要上传的文件")
    @Valid
    private List<ResourceUploadFileDTO> files;

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public Integer getResourceType() {
        return resourceType;
    }

    public void setResourceType(Integer resourceType) {
        this.resourceType = resourceType;
    }

    public List<ResourceUploadFileDTO> getFiles() {
        return files;
    }

    public void setFiles(List<ResourceUploadFileDTO> files) {
        this.files = files;
    }
}
