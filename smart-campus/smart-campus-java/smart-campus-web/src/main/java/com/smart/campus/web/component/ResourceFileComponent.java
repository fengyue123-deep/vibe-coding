package com.smart.campus.web.component;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 学生端资源文件路径解析
 * 与管理端共用 project.folder / resource.file-dir 存储根目录，用于读取课程封面与视频文件；
 * 解析后校验仍位于存储根目录内，避免路径穿越。
 */
@Component
public class ResourceFileComponent {

    @Value("${project.folder}")
    private String projectFolder;

    @Value("${resource.file-dir}")
    private String resourceFileDir;

    /**
     * 正式文件根目录
     */
    private Path fileRoot;

    @PostConstruct
    public void initRoot() {
        this.fileRoot = Paths.get(projectFolder, resourceFileDir).toAbsolutePath().normalize();
    }

    /**
     * 相对路径转正式目录下的绝对路径，越权路径返回 null
     */
    public Path resolveFile(String relativePath) {
        if (!StringUtils.hasText(relativePath)) {
            return null;
        }
        Path target = fileRoot.resolve(relativePath).normalize();
        return target.startsWith(fileRoot) ? target : null;
    }
}
