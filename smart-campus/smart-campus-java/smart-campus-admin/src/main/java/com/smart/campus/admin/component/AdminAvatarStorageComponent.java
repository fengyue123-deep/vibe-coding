package com.smart.campus.admin.component;

import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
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
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 管理端头像存储组件
 * 头像文件存放在 project.folder/admin-avatar 目录下，仅允许常见图片格式并限制大小；
 * 读取时按文件名解析物理路径并校验仍位于头像根目录内，避免路径穿越。
 */
@Component
public class AdminAvatarStorageComponent {

    private static final Logger logger = LoggerFactory.getLogger(AdminAvatarStorageComponent.class);

    /**
     * 头像存储子目录（位于 project.folder 下，与用户端头像目录隔离）
     */
    private static final String AVATAR_DIR = "admin-avatar";

    /**
     * 头像单个文件大小上限：5MB
     */
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    /**
     * 允许的图片扩展名
     */
    private static final List<String> ALLOWED_EXT = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    /**
     * 合法头像文件名：字母数字 + 图片扩展名
     */
    private static final Pattern SAFE_FILE_NAME =
            Pattern.compile("^[a-zA-Z0-9]+\\.(jpg|jpeg|png|gif|webp)$", Pattern.CASE_INSENSITIVE);

    @Value("${project.folder}")
    private String projectFolder;

    /**
     * 头像根目录
     */
    private Path avatarRoot;

    @PostConstruct
    public void initRoot() throws IOException {
        this.avatarRoot = Paths.get(projectFolder, AVATAR_DIR).toAbsolutePath().normalize();
        Files.createDirectories(this.avatarRoot);
    }

    /**
     * 保存上传的头像文件，返回生成的文件名（落库到 sys_user.avatar）
     */
    public String storeAvatar(MultipartFile file) throws BusinessException {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择要上传的头像图片");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "头像图片不能超过5MB");
        }
        String ext = resolveExt(file.getOriginalFilename());
        if (ext == null || !ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "仅支持 jpg / jpeg / png / gif / webp 格式图片");
        }
        String storedExt = "jpeg".equals(ext) ? "jpg" : ext;
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + storedExt;
        Path target = avatarRoot.resolve(fileName).normalize();
        if (!target.startsWith(avatarRoot)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "非法的头像存储路径");
        }
        try {
            file.transferTo(target.toFile());
        } catch (IOException e) {
            logger.error("头像文件保存失败：{}", fileName, e);
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "头像上传失败，请稍后重试");
        }
        return fileName;
    }

    /**
     * 按文件名解析头像物理路径，文件名非法或越权返回 null
     */
    public Path resolveAvatar(String fileName) {
        if (!StringUtils.hasText(fileName) || !SAFE_FILE_NAME.matcher(fileName).matches()) {
            return null;
        }
        Path target = avatarRoot.resolve(fileName).normalize();
        return target.startsWith(avatarRoot) ? target : null;
    }

    /**
     * 删除旧头像文件，失败仅记录日志
     */
    public void deleteAvatar(String fileName) {
        Path path = resolveAvatar(fileName);
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            logger.warn("头像文件删除失败：{}", path, e);
        }
    }

    /**
     * 按扩展名解析图片 MIME 类型
     */
    public String resolveContentType(String fileName) {
        String ext = resolveExt(fileName);
        if (ext == null) {
            return "application/octet-stream";
        }
        switch (ext) {
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "webp":
                return "image/webp";
            default:
                return "image/jpeg";
        }
    }

    private String resolveExt(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return null;
        }
        int index = fileName.lastIndexOf('.');
        if (index < 0 || index == fileName.length() - 1) {
            return null;
        }
        return fileName.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
