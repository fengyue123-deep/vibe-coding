package com.smart.campus.admin.biz;

import com.smart.campus.admin.context.AdminLoginContext;
import com.smart.campus.admin.entity.dto.ResourceDirectorySaveDTO;
import com.smart.campus.admin.entity.dto.ResourceFileUpdateDTO;
import com.smart.campus.admin.entity.dto.ResourceSortDTO;
import com.smart.campus.admin.entity.dto.ResourceTransferDTO;
import com.smart.campus.admin.entity.vo.ResourceDirectoryVO;
import com.smart.campus.admin.entity.vo.ResourceDownloadVO;
import com.smart.campus.admin.entity.vo.ResourceInfoVO;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.ResourceInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.ResourceInfoService;
import com.smart.campus.service.SysUserService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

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

    @Value("${project.folder}")
    private String projectFolder;

    @Value("${resource.file-dir}")
    private String resourceFileDir;

    private Path storageRoot;

    @PostConstruct
    public void initStorageRoot() throws IOException {
        this.storageRoot = Paths.get(projectFolder, resourceFileDir).toAbsolutePath().normalize();
        Files.createDirectories(this.storageRoot);
    }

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
                relativePath = storeFile(file, fileExt);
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
            newRelativePath = storeFile(file, fileExt);
        } catch (IOException e) {
            logger.error("资源文件保存失败", e);
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "文件保存失败，请稍后重试");
        }

        ResourceInfo bean = new ResourceInfo();
        bean.setOriginalName(originalName);
        bean.setResourcePath(newRelativePath);
        bean.setFileSize(file.getSize());
        bean.setFileExt(fileExt);
        bean.setMimeType(file.getContentType());
        bean.setStatus(STATUS_SUCCESS);
        bean.setDuration(0);
        bean.setUpdateTime(new Date());
        resourceInfoService.updateByResourceId(bean, exist.getResourceId());

        // 数据库更新成功后再清理旧文件
        deleteStoredFile(exist.getResourcePath());
    }

    /**
     * 删除文件：先删记录，再尽力清理磁盘文件
     */
    public void deleteFile(String resourceId) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        resourceInfoService.deleteByResourceId(exist.getResourceId());
        deleteStoredFile(exist.getResourcePath());
    }

    /**
     * 获取下载文件
     */
    public ResourceDownloadVO getDownloadFile(String resourceId) throws BusinessException {
        ResourceInfo exist = requireFile(resourceId);
        if (!StringUtils.hasText(exist.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "资源文件不存在");
        }
        Path path = resolveStoredPath(exist.getResourcePath());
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
     * 落盘保存文件，返回相对路径（yyyyMMdd/文件名）
     */
    private String storeFile(MultipartFile file, String fileExt) throws IOException {
        String day = LocalDate.now().format(DAY_FORMAT);
        Path dayDir = storageRoot.resolve(day);
        Files.createDirectories(dayDir);
        String storedName = newResourceId() + (StringUtils.hasText(fileExt) ? "." + fileExt : "");
        Path target = dayDir.resolve(storedName).normalize();
        if (!target.startsWith(storageRoot)) {
            throw new IOException("非法的文件存储路径");
        }
        file.transferTo(target.toFile());
        return day + "/" + storedName;
    }

    /**
     * 删除磁盘文件（相对路径），失败仅记录日志
     */
    private void deleteStoredFile(String relativePath) {
        Path path = resolveStoredPath(relativePath);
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
     * 相对路径转绝对路径，并阻止越权访问
     */
    private Path resolveStoredPath(String relativePath) {
        if (!StringUtils.hasText(relativePath)) {
            return null;
        }
        Path target = storageRoot.resolve(relativePath).normalize();
        return target.startsWith(storageRoot) ? target : null;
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
