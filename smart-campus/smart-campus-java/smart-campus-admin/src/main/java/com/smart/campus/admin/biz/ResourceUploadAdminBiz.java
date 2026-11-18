package com.smart.campus.admin.biz;

import com.smart.campus.admin.component.ResourceStorageComponent;
import com.smart.campus.admin.component.ResourceUploadRedisComponent;
import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.utils.MediaUtils;
import com.smart.campus.admin.entity.bo.ResourceUploadSession;
import com.smart.campus.admin.entity.dto.ResourceUploadCreateDTO;
import com.smart.campus.admin.entity.dto.ResourceUploadFileDTO;
import com.smart.campus.admin.entity.vo.ResourceUploadTaskVO;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ResourceInfoService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * 资源分片上传业务编排
 * 流程：创建上传任务（落库 + 写 Redis 会话）→ 逐片上传 → 合并分片并投递 Redis 队列 → 异步处理
 * 完成后文件从临时目录拷贝到按月份归档的正式目录，视频额外生成 HLS 与封面。
 */
@Service
public class ResourceUploadAdminBiz {

    private static final Logger logger = LoggerFactory.getLogger(ResourceUploadAdminBiz.class);

    private static final String ROOT_ID = "0";

    private static final Integer NODE_DIRECTORY = 1;

    private static final Integer NODE_FILE = 2;

    private static final Integer RESOURCE_TYPE_VIDEO = 1;

    private static final Integer RESOURCE_TYPE_IMAGE = 2;

    /**
     * 状态:1上传中 2转码中 3上传成功 4转码失败 5上传失败
     */
    private static final Integer STATUS_UPLOADING = 1;

    private static final Integer STATUS_PROCESSING = 2;

    private static final Integer STATUS_SUCCESS = 3;

    private static final Integer STATUS_TRANSCODE_FAILED = 4;

    private static final Integer STATUS_UPLOAD_FAILED = 5;

    /**
     * 分片大小：5MB
     */
    private static final int CHUNK_SIZE = 5 * 1024 * 1024;

    private static final int BUFFER_SIZE = 1024 * 1024;

    /**
     * 扩展名 → 资源类型（1视频 2图片 3文档 4压缩包 5其他）
     */
    private static final Map<String, Integer> EXTENSION_TYPE_MAP = new HashMap<>();

    static {
        for (String ext : new String[]{"mp4", "avi", "mov", "wmv", "flv", "mkv", "webm", "m4v", "mpg", "mpeg"}) {
            EXTENSION_TYPE_MAP.put(ext, 1);
        }
        for (String ext : new String[]{"jpg", "jpeg", "png", "gif", "bmp", "webp", "svg", "tif", "tiff"}) {
            EXTENSION_TYPE_MAP.put(ext, 2);
        }
        for (String ext : new String[]{"pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "md", "csv", "wps"}) {
            EXTENSION_TYPE_MAP.put(ext, 3);
        }
        for (String ext : new String[]{"zip", "rar", "7z", "tar", "gz", "bz2"}) {
            EXTENSION_TYPE_MAP.put(ext, 4);
        }
    }

    @Resource
    private ResourceInfoService resourceInfoService;

    @Resource
    private ResourceStorageComponent resourceStorage;

    @Resource
    private ResourceUploadRedisComponent resourceUploadRedis;

    @Value("${resource.ffmpeg-path:ffmpeg}")
    private String ffmpegPath;

    @Value("${resource.ffprobe-path:ffprobe}")
    private String ffprobePath;

    /**
     * 创建上传任务：写入资源表（状态=上传中）并缓存 Redis 上传会话
     */
    public List<ResourceUploadTaskVO> createUploadTasks(ResourceUploadCreateDTO dto) throws BusinessException {
        if (dto.getFiles() == null || dto.getFiles().isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择需要上传的文件");
        }
        String parentId = normalizeParentId(dto.getParentId());
        requireDirectory(parentId);

        Long loginUserId = AdminLoginContext.getUserId();
        Integer uploadUserId = loginUserId == null ? null : loginUserId.intValue();
        Date now = new Date();

        List<ResourceInfo> beans = new ArrayList<>(dto.getFiles().size());
        List<ResourceUploadSession> sessions = new ArrayList<>(dto.getFiles().size());
        List<ResourceUploadTaskVO> result = new ArrayList<>(dto.getFiles().size());

        for (ResourceUploadFileDTO file : dto.getFiles()) {
            String originalName = sanitizeFileName(file.getOriginalName());
            String fileExt = getExtension(originalName);
            long fileSize = file.getFileSize() == null ? 0 : file.getFileSize();
            int totalChunks = (int) Math.max(1, (fileSize + CHUNK_SIZE - 1) / CHUNK_SIZE);
            String resourceId = newResourceId();

            ResourceInfo bean = new ResourceInfo();
            bean.setResourceId(resourceId);
            bean.setParentId(parentId);
            bean.setNodeType(NODE_FILE);
            bean.setResourceName(originalName);
            bean.setOriginalName(originalName);
            bean.setResourceType(resolveResourceType(dto.getResourceType(), fileExt));
            bean.setFileSize(fileSize);
            bean.setFileExt(fileExt);
            bean.setMimeType(file.getMimeType());
            bean.setUploadUserId(uploadUserId);
            bean.setStatus(STATUS_UPLOADING);
            bean.setDuration(0);
            bean.setCreateTime(now);
            bean.setUpdateTime(now);
            beans.add(bean);

            ResourceUploadSession session = new ResourceUploadSession();
            session.setResourceId(resourceId);
            session.setOriginalName(originalName);
            session.setFileExt(fileExt);
            session.setResourceType(bean.getResourceType());
            session.setFileSize(fileSize);
            session.setMimeType(file.getMimeType());
            session.setParentId(parentId);
            session.setUploadUserId(uploadUserId);
            session.setChunkSize(CHUNK_SIZE);
            session.setTotalChunks(totalChunks);
            sessions.add(session);

            ResourceUploadTaskVO vo = new ResourceUploadTaskVO();
            vo.setResourceId(resourceId);
            vo.setResourceName(originalName);
            vo.setFileSize(fileSize);
            vo.setChunkSize(CHUNK_SIZE);
            vo.setTotalChunks(totalChunks);
            result.add(vo);
        }

        resourceInfoService.addBatch(beans);
        for (ResourceUploadSession session : sessions) {
            resourceUploadRedis.saveSession(session);
        }
        return result;
    }

    /**
     * 上传单个分片，全部分片到齐后合并并投递处理队列，返回已上传分片数
     */
    public Integer uploadChunk(String resourceId, Integer chunkIndex, MultipartFile chunk) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "资源ID不能为空");
        }
        ResourceUploadSession session = resourceUploadRedis.getSession(resourceId);
        if (session == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上传任务不存在或已过期");
        }
        checkUploadOwner(session);
        if (chunkIndex == null || chunkIndex < 0 || chunkIndex >= session.getTotalChunks()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "分片序号不合法");
        }
        if (chunk != null && chunk.getSize() > CHUNK_SIZE) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "分片大小超出限制");
        }

        Path taskDir = resourceStorage.taskTempDir(resourceId);
        try {
            Files.createDirectories(taskDir);
            Path partFile = taskDir.resolve(chunkIndex + ".part").normalize();
            if (!partFile.startsWith(taskDir)) {
                throw new IOException("非法的分片存储路径");
            }
            if (chunk == null || chunk.isEmpty()) {
                Files.write(partFile, new byte[0]);
            } else {
                chunk.transferTo(partFile.toFile());
            }
        } catch (IOException e) {
            logger.error("分片保存失败：{} #{}", resourceId, chunkIndex, e);
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "分片保存失败，请稍后重试");
        }

        int uploadedCount = countParts(taskDir);
        if (uploadedCount >= session.getTotalChunks() && isAllPartsExist(taskDir, session.getTotalChunks())) {
            mergeChunks(taskDir, session);
        }
        return uploadedCount;
    }

    /**
     * 中止上传任务：清理会话与临时分片，未完成的记录置为上传失败
     */
    public void abortTask(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "资源ID不能为空");
        }
        ResourceInfo po = resourceInfoService.getByResourceId(resourceId);
        if (po == null || !NODE_FILE.equals(po.getNodeType())) {
            return;
        }
        resourceUploadRedis.removeSession(resourceId);
        resourceStorage.deleteTaskTempDir(resourceId);
        if (STATUS_UPLOADING.equals(po.getStatus())) {
            markFailedByResourceId(resourceId, STATUS_UPLOAD_FAILED);
        }
    }

    /**
     * 查询上传任务处理状态
     */
    public Integer getTaskStatus(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "资源ID不能为空");
        }
        ResourceInfo po = resourceInfoService.getByResourceId(resourceId);
        if (po == null || !NODE_FILE.equals(po.getNodeType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上传任务不存在");
        }
        return po.getStatus();
    }

    /**
     * 异步处理已上传完成的文件：视频切割 HLS 并生成封面，图片生成缩略封面，所有文件按月归档到正式目录
     */
    public void processTask(String resourceId) {
        ResourceInfo po = resourceInfoService.getByResourceId(resourceId);
        if (po == null || !NODE_FILE.equals(po.getNodeType())) {
            return;
        }
        boolean video = RESOURCE_TYPE_VIDEO.equals(po.getResourceType());
        boolean image = RESOURCE_TYPE_IMAGE.equals(po.getResourceType());
        Path tempFile = resourceStorage.mergedTempFile(resourceId, po.getFileExt());
        if (!Files.exists(tempFile)) {
            logger.warn("资源处理失败，临时文件不存在：{}", resourceId);
            markFailed(po, video ? STATUS_TRANSCODE_FAILED : STATUS_UPLOAD_FAILED);
            return;
        }

        String month = resourceStorage.currentMonth();
        String extPart = StringUtils.hasText(po.getFileExt()) ? "." + po.getFileExt() : "";
        try {
            String relativePath;
            String coverRelativePath = null;
            int duration = 0;
            if (video) {
                Path videoDir = resourceStorage.getFileRoot().resolve(month).resolve(resourceId);
                Files.createDirectories(videoDir);
                Path formalFile = videoDir.resolve(resourceId + extPart);
                Files.copy(tempFile, formalFile, StandardCopyOption.REPLACE_EXISTING);
                // HLS 切片失败视为转码失败
                MediaUtils.generateHls(ffmpegPath, formalFile, videoDir);
                try {
                    Path coverFile = videoDir.resolve("cover.jpg");
                    MediaUtils.generateCover(ffmpegPath, formalFile, coverFile);
                    coverRelativePath = month + "/" + resourceId + "/cover.jpg";
                } catch (Exception e) {
                    logger.warn("视频封面生成失败：{}", resourceId, e);
                }
                duration = MediaUtils.probeDuration(ffprobePath, formalFile);
                relativePath = month + "/" + resourceId + "/" + resourceId + extPart;
            } else {
                Path monthDir = resourceStorage.getFileRoot().resolve(month);
                Files.createDirectories(monthDir);
                Path formalFile = monthDir.resolve(resourceId + extPart);
                Files.copy(tempFile, formalFile, StandardCopyOption.REPLACE_EXISTING);
                relativePath = month + "/" + resourceId + extPart;
                if (image) {
                    // 图片生成缩略封面，失败时退回原图，列表仍可展示与预览
                    String coverName = resourceId + "_cover.jpg";
                    try {
                        MediaUtils.generateImageCover(formalFile, monthDir.resolve(coverName));
                        coverRelativePath = month + "/" + coverName;
                    } catch (Exception e) {
                        logger.warn("图片封面生成失败：{}", resourceId, e);
                        coverRelativePath = relativePath;
                    }
                }
            }

            ResourceInfo bean = new ResourceInfo();
            bean.setResourcePath(relativePath);
            bean.setCoverPath(coverRelativePath);
            bean.setDuration(duration);
            bean.setStatus(STATUS_SUCCESS);
            bean.setUpdateTime(new Date());
            resourceInfoService.updateByResourceId(bean, resourceId);
            resourceStorage.deleteTaskTempDir(resourceId);
        } catch (Exception e) {
            logger.error("资源处理失败：{}", resourceId, e);
            markFailed(po, video ? STATUS_TRANSCODE_FAILED : STATUS_UPLOAD_FAILED);
            resourceStorage.deleteTaskTempDir(resourceId);
        }
    }

    /**
     * 合并分片：按序号拼接临时文件，更新状态并投递处理队列
     */
    private void mergeChunks(Path taskDir, ResourceUploadSession session) throws BusinessException {
        String resourceId = session.getResourceId();
        Path mergedFile = resourceStorage.mergedTempFile(resourceId, session.getFileExt());
        try (OutputStream output = new BufferedOutputStream(Files.newOutputStream(mergedFile), BUFFER_SIZE)) {
            byte[] buffer = new byte[BUFFER_SIZE];
            for (int index = 0; index < session.getTotalChunks(); index++) {
                Path partFile = taskDir.resolve(index + ".part");
                try (InputStream input = Files.newInputStream(partFile)) {
                    int length;
                    while ((length = input.read(buffer)) != -1) {
                        output.write(buffer, 0, length);
                    }
                }
            }
        } catch (IOException e) {
            logger.error("分片合并失败：{}", resourceId, e);
            resourceUploadRedis.removeSession(resourceId);
            resourceStorage.deleteTaskTempDir(resourceId);
            markFailedByResourceId(resourceId, STATUS_UPLOAD_FAILED);
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "文件合并失败，请重新上传");
        }

        // 合并成功后删除分片，仅保留合并文件等待异步处理
        for (int index = 0; index < session.getTotalChunks(); index++) {
            resourceStorage.deleteQuietly(taskDir.resolve(index + ".part"));
        }

        ResourceInfo bean = new ResourceInfo();
        bean.setStatus(STATUS_PROCESSING);
        bean.setUpdateTime(new Date());
        resourceInfoService.updateByResourceId(bean, resourceId);
        resourceUploadRedis.removeSession(resourceId);
        resourceUploadRedis.pushProcessTask(resourceId);
    }

    private int countParts(Path taskDir) {
        if (!Files.exists(taskDir)) {
            return 0;
        }
        try (Stream<Path> stream = Files.list(taskDir)) {
            return (int) stream
                    .filter(path -> path.getFileName().toString().endsWith(".part"))
                    .count();
        } catch (IOException e) {
            logger.warn("分片数量统计失败：{}", taskDir, e);
            return 0;
        }
    }

    private boolean isAllPartsExist(Path taskDir, int totalChunks) {
        for (int index = 0; index < totalChunks; index++) {
            if (!Files.exists(taskDir.resolve(index + ".part"))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 上传会话只能由创建者继续上传
     */
    private void checkUploadOwner(ResourceUploadSession session) throws BusinessException {
        Long loginUserId = AdminLoginContext.getUserId();
        if (session.getUploadUserId() != null && loginUserId != null
                && !session.getUploadUserId().equals(loginUserId.intValue())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "无权操作该上传任务");
        }
    }

    private void markFailed(ResourceInfo po, Integer status) {
        markFailedByResourceId(po.getResourceId(), status);
    }

    private void markFailedByResourceId(String resourceId, Integer status) {
        ResourceInfo bean = new ResourceInfo();
        bean.setStatus(status);
        bean.setUpdateTime(new Date());
        resourceInfoService.updateByResourceId(bean, resourceId);
    }

    private void requireDirectory(String resourceId) throws BusinessException {
        if (ROOT_ID.equals(resourceId)) {
            return;
        }
        ResourceInfo po = resourceInfoService.getByResourceId(resourceId);
        if (po == null || !NODE_DIRECTORY.equals(po.getNodeType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "目录不存在");
        }
    }

    private Integer resolveResourceType(Integer resourceType, String fileExt) {
        if (resourceType != null && resourceType >= 1 && resourceType <= 5) {
            return resourceType;
        }
        return EXTENSION_TYPE_MAP.getOrDefault(fileExt, 5);
    }

    private String sanitizeFileName(String originalFilename) {
        String name = originalFilename == null ? "" : originalFilename.replace("\\", "/");
        int index = name.lastIndexOf('/');
        if (index > -1) {
            name = name.substring(index + 1);
        }
        name = name.trim();
        return name.isEmpty() ? "未命名文件" : name;
    }

    private String getExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex > -1 ? fileName.substring(dotIndex + 1).toLowerCase() : "";
    }

    private String normalizeParentId(String parentId) {
        return StringUtils.hasText(parentId) ? parentId : ROOT_ID;
    }

    private String newResourceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
