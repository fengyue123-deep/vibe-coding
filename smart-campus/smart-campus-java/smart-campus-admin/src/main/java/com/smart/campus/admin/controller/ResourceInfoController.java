package com.smart.campus.admin.controller;

import com.smart.campus.admin.biz.ResourceInfoAdminBiz;
import com.smart.campus.admin.biz.ResourceUploadAdminBiz;
import com.smart.campus.admin.entity.dto.ResourceDeleteDTO;
import com.smart.campus.admin.entity.dto.ResourceDirectorySaveDTO;
import com.smart.campus.admin.entity.dto.ResourceFileUpdateDTO;
import com.smart.campus.admin.entity.dto.ResourceSortDTO;
import com.smart.campus.admin.entity.dto.ResourceTransferDTO;
import com.smart.campus.admin.entity.dto.ResourceUploadCreateDTO;
import com.smart.campus.admin.entity.vo.ResourceDirectoryVO;
import com.smart.campus.admin.entity.vo.ResourceDownloadVO;
import com.smart.campus.admin.entity.vo.ResourceInfoVO;
import com.smart.campus.admin.entity.vo.ResourceUploadTaskVO;
import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.query.ResourceInfoQuery;
import com.smart.campus.entity.vo.PaginationResultVo;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.exception.BusinessException;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 资源管理接口
 * 模块前缀 resourceInfo，包含目录树、目录增删改、文件列表、上传 / 重新上传 / 下载 / 转移 / 删除。
 */
@RestController
@RequestMapping("/resourceInfo")
@Validated
public class ResourceInfoController extends ABaseController {

    @Resource
    private ResourceInfoAdminBiz resourceInfoAdminBiz;

    @Resource
    private ResourceUploadAdminBiz resourceUploadAdminBiz;

    /**
     * 分页查询当前目录（含子目录）下的文件
     */
    @PostMapping("loadDataList")
    public ResponseVo<PaginationResultVo<ResourceInfoVO>> loadDataList(@RequestBody ResourceInfoQuery query) {
        return getSuccessResponseVo(resourceInfoAdminBiz.loadDataList(query));
    }

    /**
     * 加载完整目录树
     */
    @GetMapping("loadDirectoryTree")
    public ResponseVo<List<ResourceDirectoryVO>> loadDirectoryTree() {
        return getSuccessResponseVo(resourceInfoAdminBiz.loadDirectoryTree());
    }

    /**
     * 新增目录
     */
    @PostMapping("addDirectory")
    public ResponseVo<Void> addDirectory(@RequestBody @Valid ResourceDirectorySaveDTO bean) throws BusinessException {
        resourceInfoAdminBiz.addDirectory(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 修改目录（重命名 / 调整上级目录）
     */
    @PostMapping("updateDirectory")
    public ResponseVo<Void> updateDirectory(@RequestBody @Valid ResourceDirectorySaveDTO bean) throws BusinessException {
        resourceInfoAdminBiz.updateDirectory(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 目录同级排序
     */
    @PostMapping("saveDirectorySort")
    public ResponseVo<Void> saveDirectorySort(@RequestBody @Valid ResourceSortDTO bean) throws BusinessException {
        resourceInfoAdminBiz.saveDirectorySort(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除目录（目录及其子目录下的文件上移）
     */
    @PostMapping("deleteDirectory")
    public ResponseVo<Void> deleteDirectory(@RequestBody @Valid ResourceDeleteDTO bean) throws BusinessException {
        resourceInfoAdminBiz.deleteDirectory(bean.getResourceId());
        return getSuccessResponseVo(null);
    }

    /**
     * 修改文件基本信息
     */
    @PostMapping("update")
    public ResponseVo<Void> update(@RequestBody @Valid ResourceFileUpdateDTO bean) throws BusinessException {
        resourceInfoAdminBiz.updateFile(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 批量转移文件
     */
    @PostMapping("transfer")
    public ResponseVo<Void> transfer(@RequestBody @Valid ResourceTransferDTO bean) throws BusinessException {
        resourceInfoAdminBiz.transferFiles(bean);
        return getSuccessResponseVo(null);
    }

    /**
     * 上传文件（多文件）
     */
    @PostMapping("upload")
    public ResponseVo<Void> upload(@RequestParam("files") List<MultipartFile> files,
                                   @RequestParam(value = "parentId", required = false) String parentId,
                                   @RequestParam(value = "resourceType", required = false) Integer resourceType) throws BusinessException {
        resourceInfoAdminBiz.uploadFiles(files, parentId, resourceType);
        return getSuccessResponseVo(null);
    }

    /**
     * 创建分片上传任务（写入文件信息 + Redis 会话）
     */
    @PostMapping("createUploadTask")
    public ResponseVo<List<ResourceUploadTaskVO>> createUploadTask(@RequestBody @Valid ResourceUploadCreateDTO bean) throws BusinessException {
        return getSuccessResponseVo(resourceUploadAdminBiz.createUploadTasks(bean));
    }

    /**
     * 上传单个分片
     */
    @PostMapping("uploadChunk")
    public ResponseVo<Integer> uploadChunk(@RequestParam("resourceId") String resourceId,
                                           @RequestParam("chunkIndex") Integer chunkIndex,
                                           @RequestParam(value = "chunk", required = false) MultipartFile chunk) throws BusinessException {
        return getSuccessResponseVo(resourceUploadAdminBiz.uploadChunk(resourceId, chunkIndex, chunk));
    }

    /**
     * 中止上传任务
     */
    @PostMapping("abortUploadTask")
    public ResponseVo<Void> abortUploadTask(@RequestBody @Valid ResourceDeleteDTO bean) throws BusinessException {
        resourceUploadAdminBiz.abortTask(bean.getResourceId());
        return getSuccessResponseVo(null);
    }

    /**
     * 查询上传任务处理状态
     */
    @GetMapping("getUploadTaskStatus")
    public ResponseVo<Integer> getUploadTaskStatus(@RequestParam("resourceId") String resourceId) throws BusinessException {
        return getSuccessResponseVo(resourceUploadAdminBiz.getTaskStatus(resourceId));
    }

    /**
     * 重新上传文件
     */
    @PostMapping("reupload")
    public ResponseVo<Void> reupload(@RequestParam("resourceId") String resourceId,
                                     @RequestParam("file") MultipartFile file) throws BusinessException {
        resourceInfoAdminBiz.reuploadFile(resourceId, file);
        return getSuccessResponseVo(null);
    }

    /**
     * 删除文件
     */
    @PostMapping("delete")
    public ResponseVo<Void> delete(@RequestBody @Valid ResourceDeleteDTO bean) throws BusinessException {
        resourceInfoAdminBiz.deleteFile(bean.getResourceId());
        return getSuccessResponseVo(null);
    }

    /**
     * 下载文件
     */
    @GetMapping("download")
    public ResponseEntity<org.springframework.core.io.Resource> download(@RequestParam("resourceId") String resourceId) throws BusinessException {
        ResourceDownloadVO download = resourceInfoAdminBiz.getDownloadFile(resourceId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(download.getContentType()))
                .body(download.getResource());
    }
}
