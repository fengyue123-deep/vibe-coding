package com.smart.campus.admin.entity.vo;

import org.springframework.core.io.Resource;

/**
 * 管理端头像文件视图对象
 * 承载头像二进制文件的读取结果，由 Controller 直接写入响应体。
 */
public class AvatarFileAdminVO {

    /**
     * 文件资源
     */
    private final Resource resource;

    /**
     * 文件名
     */
    private final String fileName;

    /**
     * 内容类型
     */
    private final String contentType;

    public AvatarFileAdminVO(Resource resource, String fileName, String contentType) {
        this.resource = resource;
        this.fileName = fileName;
        this.contentType = contentType;
    }

    public Resource getResource() {
        return resource;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContentType() {
        return contentType;
    }
}
