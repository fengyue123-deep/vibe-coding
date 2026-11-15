package com.smart.campus.admin.component;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * 资源文件存储路径与落地工具
 * 正式文件按月份归档到 resource.file-dir 下；分片上传的临时文件放在 resource.temp-dir 下，
 * 两者均位于 project.folder 根目录内。
 */
@Component
public class ResourceStorageComponent {

    private static final Logger logger = LoggerFactory.getLogger(ResourceStorageComponent.class);

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    @Value("${project.folder}")
    private String projectFolder;

    @Value("${resource.file-dir}")
    private String resourceFileDir;

    @Value("${resource.temp-dir}")
    private String resourceTempDir;

    /**
     * 正式文件根目录
     */
    private Path fileRoot;

    /**
     * 分片上传临时目录
     */
    private Path tempRoot;

    @PostConstruct
    public void initRoots() throws IOException {
        this.fileRoot = Paths.get(projectFolder, resourceFileDir).toAbsolutePath().normalize();
        this.tempRoot = Paths.get(projectFolder, resourceTempDir).toAbsolutePath().normalize();
        Files.createDirectories(this.fileRoot);
        Files.createDirectories(this.tempRoot);
    }

    public Path getFileRoot() {
        return fileRoot;
    }

    public Path getTempRoot() {
        return tempRoot;
    }

    /**
     * 当前月份目录（yyyyMM），正式文件按月份归档
     */
    public String currentMonth() {
        return LocalDate.now().format(MONTH_FORMAT);
    }

    /**
     * 保存上传文件到正式目录的当前月份目录下，返回相对路径（yyyyMM/文件名）
     */
    public String storeFile(MultipartFile file, String fileExt) throws IOException {
        String month = currentMonth();
        Path monthDir = fileRoot.resolve(month);
        Files.createDirectories(monthDir);
        String storedName = newResourceId() + (StringUtils.hasText(fileExt) ? "." + fileExt : "");
        Path target = monthDir.resolve(storedName).normalize();
        if (!target.startsWith(fileRoot)) {
            throw new IOException("非法的文件存储路径");
        }
        file.transferTo(target.toFile());
        return month + "/" + storedName;
    }

    /**
     * 分片上传的临时目录：temp/{resourceId}
     */
    public Path taskTempDir(String resourceId) {
        Path dir = tempRoot.resolve(resourceId).normalize();
        if (!dir.startsWith(tempRoot)) {
            throw new IllegalArgumentException("非法的临时目录");
        }
        return dir;
    }

    /**
     * 分片合并后的临时文件：temp/{resourceId}/{resourceId}.ext
     */
    public Path mergedTempFile(String resourceId, String fileExt) {
        String name = resourceId + (StringUtils.hasText(fileExt) ? "." + fileExt : "");
        return taskTempDir(resourceId).resolve(name);
    }

    /**
     * 删除某个上传任务的临时目录（含尚未合并的分片）
     */
    public void deleteTaskTempDir(String resourceId) {
        if (!StringUtils.hasText(resourceId)) {
            return;
        }
        Path dir = taskTempDir(resourceId);
        if (!Files.exists(dir)) {
            return;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(dir)) {
            stream.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    logger.warn("临时文件删除失败：{}", path, e);
                }
            });
        } catch (IOException e) {
            logger.warn("临时目录清理失败：{}", dir, e);
        }
    }

    /**
     * 相对路径转正式目录下的绝对路径，并阻止越权访问
     */
    public Path resolveFile(String relativePath) {
        if (!StringUtils.hasText(relativePath)) {
            return null;
        }
        Path target = fileRoot.resolve(relativePath).normalize();
        return target.startsWith(fileRoot) ? target : null;
    }

    /**
     * 删除正式目录下的相对路径文件，失败仅记录日志
     */
    public void deleteRelativeFile(String relativePath) {
        Path path = resolveFile(relativePath);
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.warn("资源文件删除失败：{}", path, e);
        }
    }

    /**
     * 递归删除正式目录下的子目录（仅允许 fileRoot 内的路径），失败仅记录日志
     */
    public void deleteDirectoryQuietly(Path dir) {
        if (dir == null) {
            return;
        }
        Path target = dir.toAbsolutePath().normalize();
        if (!target.startsWith(fileRoot) || target.equals(fileRoot)) {
            return;
        }
        if (!Files.exists(target)) {
            return;
        }
        try (java.util.stream.Stream<Path> stream = Files.walk(target)) {
            stream.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    logger.warn("资源目录删除失败：{}", path, e);
                }
            });
        } catch (IOException e) {
            logger.warn("资源目录清理失败：{}", target, e);
        }
    }

    /**
     * 删除绝对路径文件，失败仅记录日志
     */
    public void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.warn("文件删除失败：{}", path, e);
        }
    }

    private String newResourceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
