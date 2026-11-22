package com.smart.campus.admin.biz;

import com.smart.campus.admin.component.ResourceStorageComponent;
import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.utils.MediaUtils;
import com.smart.campus.admin.entity.dto.ResourceDirectorySaveDTO;
import com.smart.campus.admin.entity.dto.ResourceFileUpdateDTO;
import com.smart.campus.admin.entity.dto.ResourceSortDTO;
import com.smart.campus.admin.entity.dto.ResourceTransferDTO;
import com.smart.campus.admin.entity.vo.ResourceDirectoryVO;
import com.smart.campus.admin.entity.vo.ResourceDownloadVO;
import com.smart.campus.admin.entity.vo.ResourceInfoVO;
import com.smart.campus.admin.entity.vo.ResourcePlayVO;
import com.smart.campus.admin.entity.vo.ResourceUploaderOptionVO;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ResourceInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ResourceInfoService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.RedisUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 资源管理业务编排
 * 目录与文件统一存放在 resource_info：node_type=1 为目录、2 为文件，parent_id=0 为根节点。
 * 负责目录树组装、目录 CRUD（删除目录时文件上移）、文件上传 / 重新上传 / 下载 / 转移。
 */
@Service
public class ResourceInfoAdminBiz {

    private static final Logger logger = LoggerFactory.getLogger(ResourceInfoAdminBiz.class);

    /**
     * 根节点ID
     */
    public static final String ROOT_ID = "0";

    /**
     * 节点类型：目录
     */
    private static final Integer NODE_DIRECTORY = 1;

    /**
     * 节点类型：文件
     */
    private static final Integer NODE_FILE = 2;

    /**
     * 文件状态：上传成功
     */
    private static final Integer STATUS_SUCCESS = 3;

    /**
     * 视频播放凭证 Redis 前缀：播放器无法携带 adminToken 请求头，用短期凭证换取视频流
     */
    private static final String PLAY_TICKET_PREFIX = "smart-campus:resource:play:";

    /**
     * 视频播放凭证有效期
     */
    private static final Duration PLAY_TICKET_TTL = Duration.ofHours(2);

    /**
     * HLS 切片索引文件名
     */
    private static final String HLS_PLAYLIST_NAME = "index.m3u8";

    /**
     * HLS 分片文件名规则（segment_00000.ts）
     */
    private static final Pattern HLS_SEGMENT_PATTERN = Pattern.compile("^segment_\\d{5}\\.ts$");

    private static final String HLS_PLAYLIST_CONTENT_TYPE = "application/vnd.apple.mpegurl";

    private static final String HLS_SEGMENT_CONTENT_TYPE = "video/mp2t";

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
    private SysUserService sysUserService;

    @Resource
    private ResourceStorageComponent resourceStorage;

    @Resource
    private RedisUtils redisUtils;

    /**
     * 分页查询当前目录（含子目录）下的文件
     */
    public PaginationResultVo<ResourceInfoVO> loadDataList(ResourceInfoQuery query) {
        query.setNodeType(NODE_FILE);
        String parentId = normalizeParentId(query.getParentId());
        // 选中根目录时不做父级过滤（展示全部文件）；选中普通目录时按子树过滤
        if (!ROOT_ID.equals(parentId)) {
            Set<String> scope = collectSubtreeIds(loadAllDirectories(), parentId);
            query.setParentId(null);
            query.setParentIdList(new ArrayList<>(scope));
        } else {
            query.setParentId(null);
        }
        if (!StringUtils.hasText(query.getOrderBy())) {
            query.setOrderBy("create_time desc");
        }
        PaginationResultVo<ResourceInfo> page = resourceInfoService.findListByPage(query);
        Map<Integer, String> uploaderNameMap = loadUploaderNameMap(page.getList());
        List<ResourceInfoVO> voList = page.getList().stream()
                .map(po -> convert(po, uploaderNameMap))
                .collect(Collectors.toList());
        return new PaginationResultVo<>(page.getTotalCount(), page.getPageSize(), page.getPageNo(), page.getPageTotal(), voList);
    }

    /**
     * 加载上传过文件的上传人选项（按名称排序），供资源选择弹窗按上传人筛选
     */
    public List<ResourceUploaderOptionVO> getUploaderOptions() {
        List<Integer> uploaderIds = resourceInfoService.findUploaderIds();
        if (uploaderIds == null || uploaderIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> userIds = uploaderIds.stream().filter(java.util.Objects::nonNull)
                .map(Integer::longValue).collect(Collectors.toList());
        List<ResourceUploaderOptionVO> options = new ArrayList<>();
        for (SysUser user : sysUserService.findListByUserIds(userIds)) {
            String name = StringUtils.hasText(user.getRealName()) ? user.getRealName() : user.getUsername();
            options.add(new ResourceUploaderOptionVO(user.getUserId(), name));
        }
        options.sort((a, b) -> String.valueOf(a.getRealName()).compareTo(String.valueOf(b.getRealName())));
        return options;
    }

    /**
     * 加载完整目录树（含虚拟根节点"全部资源"），并统计各目录下的文件总数
     */
    public List<ResourceDirectoryVO> loadDirectoryTree() {
        List<ResourceInfo> directories = loadAllDirectories();
        Map<String, Integer> directCountMap = loadFileCountMap();

        Map<String, ResourceDirectoryVO> voMap = new LinkedHashMap<>();
        for (ResourceInfo directory : directories) {
            ResourceDirectoryVO vo = new ResourceDirectoryVO();
            vo.setResourceId(directory.getResourceId());
            vo.setParentId(normalizeParentId(directory.getParentId()));
            vo.setResourceName(directory.getResourceName());
            vo.setSortOrder(directory.getSortOrder());
            vo.setFileCount(directCountMap.getOrDefault(directory.getResourceId(), 0));
            voMap.put(vo.getResourceId(), vo);
        }

        ResourceDirectoryVO root = new ResourceDirectoryVO();
        root.setResourceId(ROOT_ID);
        root.setParentId(null);
        root.setResourceName("全部资源");
        root.setSortOrder(0);
        root.setFileCount(directCountMap.getOrDefault(ROOT_ID, 0));

        for (ResourceDirectoryVO vo : voMap.values()) {
            ResourceDirectoryVO parent = voMap.get(vo.getParentId());
            if (parent == null) {
                root.getChildren().add(vo);
            } else {
                parent.getChildren().add(vo);
            }
        }

        for (ResourceDirectoryVO child : root.getChildren()) {
            root.setFileCount(root.getFileCount() + accumulateFileCount(child));
        }
        return Collections.singletonList(root);
    }

    /**
     * 新增目录
     */
    public void addDirectory(ResourceDirectorySaveDTO dto) throws BusinessException {
        String parentId = normalizeParentId(dto.getParentId());
        requireDirectory(parentId);
        String name = dto.getResourceName().trim();
        checkDuplicateDirectoryName(parentId, name, null);

        ResourceInfo bean = new ResourceInfo();
        bean.setResourceId(newResourceId());
        bean.setParentId(parentId);
        bean.setNodeType(NODE_DIRECTORY);
        bean.setResourceName(name);
        bean.setSortOrder(nextDirectorySort(parentId));
        bean.setStatus(1);
        Date now = new Date();
        bean.setCreateTime(now);
        bean.setUpdateTime(now);
        resourceInfoService.add(bean);
    }

    /**
     * 修改目录（重命名 / 调整上级目录）
     */
    public void updateDirectory(ResourceDirectorySaveDTO dto) throws BusinessException {
        ResourceInfo exist = requireDirectory(dto.getResourceId());
        if (exist == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "目录不存在");
        }
        String targetParentId = normalizeParentId(dto.getParentId());
        if (exist.getResourceId().equals(targetParentId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上级目录不能选择自身");
        }
        requireDirectory(targetParentId);
        // 不能移动到自身或子目录下，避免形成环
        Set<String> subtreeIds = collectSubtreeIds(loadAllDirectories(), exist.getResourceId());
        if (subtreeIds.contains(targetParentId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "上级目录不能选择自身或子目录");
        }
        String name = dto.getResourceName().trim();
        checkDuplicateDirectoryName(targetParentId, name, exist.getResourceId());

        ResourceInfo bean = new ResourceInfo();
        bean.setResourceName(name);
        bean.setParentId(targetParentId);
        bean.setUpdateTime(new Date());
        resourceInfoService.updateByResourceId(bean, exist.getResourceId());
    }

    /**
     * 删除目录：目录及其子目录下的文件上移到被删目录的上级目录，再删除整棵目录子树
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteDirectory(String resourceId) throws BusinessException {
        ResourceInfo exist = requireDirectory(resourceId);
        if (exist == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "目录不存在");
        }
        Set<String> subtreeIds = collectSubtreeIds(loadAllDirectories(), exist.getResourceId());
        String targetParentId = normalizeParentId(exist.getParentId());
        // 仅移动文件（node_type=2），目录在下一步整体删除
        resourceInfoService.updateParentIdByParentIds(targetParentId, new ArrayList<>(subtreeIds), NODE_FILE);
        resourceInfoService.deleteByResourceIds(new ArrayList<>(subtreeIds));
    }

    /**
     * 目录同级排序：仅允许同一上级目录下的目录重新排序
     */
    public void saveDirectorySort(ResourceSortDTO dto) throws BusinessException {
        String parentId = normalizeParentId(dto.getParentId());
        requireDirectory(parentId);
        // 校验传入的目录均属于该上级目录，防止跨级排序
        Set<String> siblingIds = loadAllDirectories().stream()
                .filter(item -> parentId.equals(normalizeParentId(item.getParentId())))
                .map(ResourceInfo::getResourceId)
                .collect(Collectors.toSet());
        for (String resourceId : dto.getResourceIds()) {
            if (!siblingIds.contains(resourceId)) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "仅支持同级目录排序");
            }
        }

        Date now = new Date();
        List<ResourceInfo> beans = new ArrayList<>(dto.getResourceIds().size());
        int sort = 1;
        for (String resourceId : dto.getResourceIds()) {
            ResourceInfo bean = new ResourceInfo();
            bean.setResourceId(resourceId);
            bean.setSortOrder(sort++);
            bean.setUpdateTime(now);
            beans.add(bean);
        }
        resourceInfoService.updateSortBatch(beans);
    }

    /**
     * 修改文件基本信息
     */
    public void updateFile(ResourceFileUpdateDTO dto) throws BusinessException {
        ResourceInfo exist = requireFile(dto.getResourceId());
        String parentId = normalizeParentId(dto.getParentId());
        requireDirectory(parentId);

        ResourceInfo bean = new ResourceInfo();
        bean.setResourceName(dto.getResourceName().trim());
        bean.setResourceType(dto.getResourceType());
        bean.setParentId(parentId);
        bean.setDescription(dto.getDescription());
        bean.setUpdateTime(new Date());
        resourceInfoService.updateByResourceId(bean, exist.getResourceId());
    }

    /**
     * 批量转移文件到目标目录
     */
    public void transferFiles(ResourceTransferDTO dto) throws BusinessException {
        String targetParentId = normalizeParentId(dto.getTargetParentId());
        requireDirectory(targetParentId);
        resourceInfoService.updateParentIdByResourceIds(targetParentId, dto.getResourceIds(), NODE_FILE);
    }

    /**
     * 上传文件（支持多文件），落盘后批量写入资源表
     */
    public void uploadFiles(List<MultipartFile> files, String parentId, Integer resourceType) throws BusinessException {
        if (files == null || files.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择需要上传的文件");
        }
        String targetParentId = normalizeParentId(parentId);
        requireDirectory(targetParentId);

        Long loginUserId = AdminLoginContext.getUserId();
        Date now = new Date();
        List<ResourceInfo> beans = new ArrayList<>(files.size());
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty() || !StringUtils.hasText(file.getOriginalFilename())) {
                continue;
            }
            String originalName = sanitizeFileName(file.getOriginalFilename());
            String fileExt = getExtension(originalName);
            String relativePath;
            try {
                relativePath = resourceStorage.storeFile(file, fileExt);
            } catch (IOException e) {
                logger.error("资源文件保存失败", e);
                throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "文件保存失败，请稍后重试");
            }

            ResourceInfo bean = new ResourceInfo();
            bean.setResourceId(newResourceId());
            bean.setParentId(targetParentId);
            bean.setNodeType(NODE_FILE);
            bean.setResourceName(originalName);
            bean.setOriginalName(originalName);
            bean.setResourceType(resolveResourceType(resourceType, fileExt));
            bean.setResourcePath(relativePath);
            bean.setFileSize(file.getSize());
            bean.setFileExt(fileExt);
            bean.setMimeType(file.getContentType());
            bean.setUploadUserId(loginUserId == null ? null : loginUserId.intValue());
            bean.setStatus(STATUS_SUCCESS);
            bean.setDuration(0);
            bean.setCreateTime(now);
            bean.setUpdateTime(now);
            beans.add(bean);
        }
        if (beans.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择需要上传的文件");
        }
        resourceInfoService.addBatch(beans);
    }

    /**
     * 重新上传文件：保存新文件后替换资源文件信息，并删除旧文件
     */
    public void reuploadFile(String resourceId, MultipartFile file) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        if (file == null || file.isEmpty() || !StringUtils.hasText(file.getOriginalFilename())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "请选择需要上传的文件");
        }
        String originalName = sanitizeFileName(file.getOriginalFilename());
        String fileExt = getExtension(originalName);
        String newRelativePath;
        try {
            newRelativePath = resourceStorage.storeFile(file, fileExt);
        } catch (IOException e) {
            logger.error("资源文件保存失败", e);
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "文件保存失败，请稍后重试");
        }

        // 图片重新上传后同步重建缩略封面，失败时退回原图，列表仍可展示与预览
        String coverRelativePath = null;
        if (Integer.valueOf(2).equals(exist.getResourceType())) {
            coverRelativePath = regenerateImageCover(exist.getResourceId(), newRelativePath);
        }

        ResourceInfo bean = new ResourceInfo();
        bean.setOriginalName(originalName);
        bean.setResourcePath(newRelativePath);
        bean.setFileSize(file.getSize());
        bean.setFileExt(fileExt);
        bean.setMimeType(file.getContentType());
        bean.setCoverPath(coverRelativePath);
        bean.setStatus(STATUS_SUCCESS);
        bean.setDuration(0);
        bean.setUpdateTime(new Date());
        resourceInfoService.updateByResourceId(bean, exist.getResourceId());

        // 数据库更新成功后再清理旧文件与旧封面（新封面同月同名时复用，不能删除）
        resourceStorage.deleteRelativeFile(exist.getResourcePath());
        if (StringUtils.hasText(exist.getCoverPath())
                && !exist.getCoverPath().equals(exist.getResourcePath())
                && !exist.getCoverPath().equals(coverRelativePath)) {
            resourceStorage.deleteRelativeFile(exist.getCoverPath());
        }
    }

    /**
     * 重新生成图片缩略封面，返回封面相对路径；生成失败退回原图路径
     */
    private String regenerateImageCover(String resourceId, String imageRelativePath) {
        Path imageFile = resourceStorage.resolveFile(imageRelativePath);
        if (imageFile == null || imageFile.getParent() == null) {
            return imageRelativePath;
        }
        String coverName = resourceId + "_cover.jpg";
        Path coverFile = imageFile.getParent().resolve(coverName);
        try {
            MediaUtils.generateImageCover(imageFile, coverFile);
            String dir = imageRelativePath.substring(0, imageRelativePath.lastIndexOf('/') + 1);
            return dir + coverName;
        } catch (Exception e) {
            logger.warn("图片封面生成失败：{}", resourceId, e);
            return imageRelativePath;
        }
    }

    /**
     * 删除文件：先删记录，再尽力清理磁盘文件
     */
    public void deleteFile(String resourceId) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        resourceInfoService.deleteByResourceId(exist.getResourceId());
        // 视频的 HLS 切片与封面放在以资源ID命名的目录下，删除记录时一并清理
        if (Integer.valueOf(1).equals(exist.getResourceType())) {
            Path videoFile = resourceStorage.resolveFile(exist.getResourcePath());
            resourceStorage.deleteDirectoryQuietly(videoFile == null ? null : videoFile.getParent());
        } else {
            resourceStorage.deleteRelativeFile(exist.getResourcePath());
            // 图片封面单独存放时一并清理
            if (StringUtils.hasText(exist.getCoverPath()) && !exist.getCoverPath().equals(exist.getResourcePath())) {
                resourceStorage.deleteRelativeFile(exist.getCoverPath());
            }
        }
    }

    /**
     * 获取下载文件
     */
    public ResourceDownloadVO getDownloadFile(String resourceId) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        if (!StringUtils.hasText(exist.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "资源文件不存在");
        }
        Path path = resourceStorage.resolveFile(exist.getResourcePath());
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "资源文件不存在");
        }
        String fileName = StringUtils.hasText(exist.getOriginalName()) ? exist.getOriginalName() : exist.getResourceName();
        String contentType = StringUtils.hasText(exist.getMimeType())
                ? exist.getMimeType()
                : "application/octet-stream";
        return new ResourceDownloadVO(new FileSystemResource(path), fileName, contentType);
    }

    /**
     * 获取资源封面文件（视频由 ffmpeg 截图生成，图片为缩略图或原图兜底）
     */
    public ResourceDownloadVO getCoverFile(String resourceId) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        if (!StringUtils.hasText(exist.getCoverPath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "资源封面不存在");
        }
        Path path = resourceStorage.resolveFile(exist.getCoverPath());
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "资源封面不存在");
        }
        String fileName = path.getFileName().toString();
        return new ResourceDownloadVO(new FileSystemResource(path), fileName, resolveImageContentType(fileName));
    }

    /**
     * 创建视频播放凭证：播放器无法自定义请求头，用短期凭证代替 adminToken 访问视频流
     */
    public ResourcePlayVO createPlayTicket(String resourceId) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        if (!Integer.valueOf(1).equals(exist.getResourceType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "仅视频支持在线播放");
        }
        if (!STATUS_SUCCESS.equals(exist.getStatus()) || !StringUtils.hasText(exist.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "视频尚未处理完成，请稍后再试");
        }
        Path path = requirePlayPath(exist);

        String ticket = UUID.randomUUID().toString().replace("-", "");
        redisUtils.set(PLAY_TICKET_PREFIX + ticket, resourceId, PLAY_TICKET_TTL);

        ResourcePlayVO vo = new ResourcePlayVO();
        vo.setTicket(ticket);
        // 处理完成的视频会在文件同目录生成 HLS 索引，存在则优先走切片播放
        Path playlist = path.getParent().resolve(HLS_PLAYLIST_NAME);
        vo.setHls(Files.exists(playlist));
        return vo;
    }

    /**
     * 根据播放凭证取原始视频文件（HLS 不可用时的兜底播放）
     */
    public ResourceDownloadVO getPlayFile(String ticket) throws BusinessException {
        ResourceInfo exist = requirePlayResource(ticket);
        Path path = requirePlayPath(exist);
        String fileName = StringUtils.hasText(exist.getOriginalName()) ? exist.getOriginalName() : exist.getResourceName();
        return new ResourceDownloadVO(new FileSystemResource(path), fileName, resolveVideoContentType(exist));
    }

    /**
     * 根据播放凭证取 HLS 切片索引或分片文件
     */
    public ResourceDownloadVO getHlsFile(String ticket, String fileName) throws BusinessException {
        ResourceInfo exist = requirePlayResource(ticket);
        Path videoPath = requirePlayPath(exist);
        // 仅允许索引与规则命名的分片，避免路径穿越
        if (!isHlsFileName(fileName)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放文件不存在");
        }
        Path dir = videoPath.getParent();
        Path filePath = dir == null ? null : dir.resolve(fileName).normalize();
        if (filePath == null || !filePath.startsWith(dir) || !Files.exists(filePath)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放文件不存在");
        }
        String contentType = HLS_PLAYLIST_NAME.equals(fileName) ? HLS_PLAYLIST_CONTENT_TYPE : HLS_SEGMENT_CONTENT_TYPE;
        return new ResourceDownloadVO(new FileSystemResource(filePath), fileName, contentType);
    }

    /**
     * 播放凭证 → 视频资源，凭证非法 / 过期或文件不存在时拒绝访问
     */
    private ResourceInfo requirePlayResource(String ticket) throws BusinessException {
        if (!StringUtils.hasText(ticket)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放凭证无效或已过期，请重新打开视频");
        }
        String resourceId = redisUtils.get(PLAY_TICKET_PREFIX + ticket);
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放凭证无效或已过期，请重新打开视频");
        }
        ResourceInfo exist = requireFile(resourceId);
        if (!STATUS_SUCCESS.equals(exist.getStatus()) || !StringUtils.hasText(exist.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "视频文件不存在");
        }
        return exist;
    }

    /**
     * 解析视频文件物理路径，文件缺失时拒绝访问
     */
    private Path requirePlayPath(ResourceInfo exist) throws BusinessException {
        Path path = resourceStorage.resolveFile(exist.getResourcePath());
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "视频文件不存在");
        }
        return path;
    }

    private boolean isHlsFileName(String fileName) {
        return HLS_PLAYLIST_NAME.equals(fileName)
                || (fileName != null && HLS_SEGMENT_PATTERN.matcher(fileName).matches());
    }

    /**
     * 视频 MIME 类型：优先用上传时记录的，缺失时按扩展名兜底
     */
    private String resolveVideoContentType(ResourceInfo exist) {
        String mimeType = exist.getMimeType();
        if (StringUtils.hasText(mimeType) && mimeType.startsWith("video/")) {
            return mimeType;
        }
        String ext = exist.getFileExt() == null ? "" : exist.getFileExt().toLowerCase();
        switch (ext) {
            case "webm":
                return "video/webm";
            case "ogg":
                return "video/ogg";
            case "mov":
                return "video/quicktime";
            case "m4v":
            case "mp4":
                return "video/mp4";
            default:
                return "application/octet-stream";
        }
    }

    /**
     * 图片 MIME 类型：按封面文件扩展名（图片封面失败时会退回原图）
     */
    private String resolveImageContentType(String fileName) {
        switch (getExtension(fileName)) {
            case "png":
                return "image/png";
            case "gif":
                return "image/gif";
            case "webp":
                return "image/webp";
            case "bmp":
                return "image/bmp";
            case "svg":
                return "image/svg+xml";
            case "tif":
            case "tiff":
                return "image/tiff";
            default:
                return "image/jpeg";
        }
    }

    /**
     * 查询全部目录（按排序权重、创建时间升序）
     */
    private List<ResourceInfo> loadAllDirectories() {
        ResourceInfoQuery query = new ResourceInfoQuery();
        query.setNodeType(NODE_DIRECTORY);
        query.setOrderBy("sort_order asc, create_time asc");
        return resourceInfoService.findListByParam(query);
    }

    /**
     * 父节点ID → 直属文件数量
     */
    private Map<String, Integer> loadFileCountMap() {
        Map<String, Integer> map = new HashMap<>();
        for (Map<String, Object> row : resourceInfoService.findFileCountGroupByParent()) {
            Object parentId = row.get("parentId");
            Object total = row.get("total");
            if (parentId == null || total == null) {
                continue;
            }
            map.put(String.valueOf(parentId), ((Number) total).intValue());
        }
        return map;
    }

    /**
     * 递归累计目录（含子目录）下的文件数量
     */
    private int accumulateFileCount(ResourceDirectoryVO node) {
        int total = node.getFileCount() == null ? 0 : node.getFileCount();
        for (ResourceDirectoryVO child : node.getChildren()) {
            total += accumulateFileCount(child);
        }
        node.setFileCount(total);
        return total;
    }

    /**
     * 收集目录自身及所有子孙目录ID
     */
    private Set<String> collectSubtreeIds(List<ResourceInfo> directories, String rootId) {
        Map<String, List<String>> childrenMap = new HashMap<>();
        for (ResourceInfo directory : directories) {
            childrenMap.computeIfAbsent(normalizeParentId(directory.getParentId()), key -> new ArrayList<>())
                    .add(directory.getResourceId());
        }
        Set<String> ids = new LinkedHashSet<>();
        Deque<String> queue = new ArrayDeque<>();
        queue.add(rootId);
        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (!ids.add(current)) {
                continue;
            }
            for (String child : childrenMap.getOrDefault(current, Collections.emptyList())) {
                if (!ids.contains(child)) {
                    queue.add(child);
                }
            }
        }
        return ids;
    }

    /**
     * 校验并返回目录；根节点（"0"）返回 null
     */
    private ResourceInfo requireDirectory(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId) || ROOT_ID.equals(resourceId)) {
            return null;
        }
        ResourceInfo po = resourceInfoService.getByResourceId(resourceId);
        if (po == null || !NODE_DIRECTORY.equals(po.getNodeType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "目录不存在");
        }
        return po;
    }

    /**
     * 校验并返回文件
     */
    private ResourceInfo requireFile(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "资源ID不能为空");
        }
        ResourceInfo po = resourceInfoService.getByResourceId(resourceId);
        if (po == null || !NODE_FILE.equals(po.getNodeType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "资源不存在");
        }
        return po;
    }

    /**
     * 同级目录重名校验
     */
    private void checkDuplicateDirectoryName(String parentId, String name, String excludeId) throws BusinessException {
        ResourceInfoQuery query = new ResourceInfoQuery();
        query.setParentId(parentId);
        query.setNodeType(NODE_DIRECTORY);
        query.setResourceName(name);
        for (ResourceInfo item : resourceInfoService.findListByParam(query)) {
            if (excludeId == null || !excludeId.equals(item.getResourceId())) {
                throw new BusinessException(ResponseCodeEnum.CODE_601.getCode(), "同级目录下已存在同名目录");
            }
        }
    }

    /**
     * 目录排序值：同级目录数量 + 1
     */
    private Integer nextDirectorySort(String parentId) {
        ResourceInfoQuery query = new ResourceInfoQuery();
        query.setParentId(parentId);
        query.setNodeType(NODE_DIRECTORY);
        Integer count = resourceInfoService.findCountByParam(query);
        return count == null ? 1 : count + 1;
    }

    /**
     * 上传用户ID → 姓名 映射（当前页去重后批量查询）
     */
    private Map<Integer, String> loadUploaderNameMap(List<ResourceInfo> list) {
        Set<Long> userIds = list.stream()
                .map(ResourceInfo::getUploadUserId)
                .filter(java.util.Objects::nonNull)
                .map(Integer::longValue)
                .collect(Collectors.toSet());
        Map<Integer, String> map = new HashMap<>();
        if (userIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(userIds))) {
            map.put(user.getUserId().intValue(), user.getRealName());
        }
        return map;
    }

    private ResourceInfoVO convert(ResourceInfo po, Map<Integer, String> uploaderNameMap) {
        ResourceInfoVO vo = new ResourceInfoVO();
        BeanUtils.copyProperties(po, vo);
        vo.setUploaderName(po.getUploadUserId() == null ? null : uploaderNameMap.get(po.getUploadUserId()));
        return vo;
    }

    /**
     * 资源类型：优先采用前端选择，缺省时按扩展名推断
     */
    private Integer resolveResourceType(Integer resourceType, String fileExt) {
        if (resourceType != null && resourceType >= 1 && resourceType <= 5) {
            return resourceType;
        }
        return EXTENSION_TYPE_MAP.getOrDefault(fileExt, 5);
    }

    /**
     * 文件名仅保留最后一段，避免路径穿越
     */
    private String sanitizeFileName(String originalFilename) {
        String name = originalFilename.replace("\\", "/");
        int index = name.lastIndexOf('/');
        if (index > -1) {
            name = name.substring(index + 1);
        }
        return name.trim();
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
