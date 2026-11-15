package com.smart.campus.admin.entity.vo;

/**
 * 分片上传任务返回视图对象
 */
public class ResourceUploadTaskVO {

    /**
     * 资源ID
     */
    private String resourceId;

    /**
     * 资源名称（原始文件名）
     */
    private String resourceName;

    /**
     * 文件大小（字节）
     */
    private Long fileSize;

    /**
     * 分片大小（字节）
     */
    private Integer chunkSize;

    /**
     * 分片总数
     */
    private Integer totalChunks;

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

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Integer getChunkSize() {
        return chunkSize;
    }

    public void setChunkSize(Integer chunkSize) {
        this.chunkSize = chunkSize;
    }

    public Integer getTotalChunks() {
        return totalChunks;
    }

    public void setTotalChunks(Integer totalChunks) {
        this.totalChunks = totalChunks;
    }
}
