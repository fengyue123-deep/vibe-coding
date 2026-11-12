package com.smart.campus.admin.entity.vo;

import org.springframework.core.io.Resource;

/**
 * 资源文件下载载体
 * 仅供 Controller 组装下载响应使用，不参与 JSON 序列化。
 */
public class ResourceDownloadVO {

    /**
     * 物理文件资源
     */
    private Resource resource;

    /**
     * 下载文件名（原始文件名）
     */
    private String fileName;

    /**
     * MIME 类型
     */
    private String contentType;

    public ResourceDownloadVO() {
    }

    public ResourceDownloadVO(Resource resource, String fileName, String contentType) {
        this.resource = resource;
        this.fileName = fileName;
        this.contentType = contentType;
    }

    public Resource getResource() {
        return resource;
    }

    public void setResource(Resource resource) {
        this.resource = resource;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}
