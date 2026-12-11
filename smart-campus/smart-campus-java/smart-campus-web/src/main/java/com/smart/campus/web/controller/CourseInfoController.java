package com.smart.campus.web.controller;

import com.smart.campus.controller.ABaseController;
import com.smart.campus.entity.vo.ResponseVo;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.web.biz.CourseInfoWebBiz;
import com.smart.campus.web.entity.vo.CourseDetailWebVO;
import com.smart.campus.web.entity.vo.CourseInfoWebVO;
import com.smart.campus.web.entity.vo.ResourceFileWebVO;
import com.smart.campus.web.entity.vo.ResourcePlayWebVO;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRange;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * 学生端课程接口
 * 模块前缀 courseInfo：课程列表 / 课程详情（章节、课时、资源）。
 */
@RestController
@RequestMapping("/courseInfo")
@Validated
public class CourseInfoController extends ABaseController {

    @Resource
    private CourseInfoWebBiz courseInfoWebBiz;

    /**
     * 学生课程列表（当前班级关联的有效课程）
     */
    @GetMapping("loadCourseInfoList")
    public ResponseVo<List<CourseInfoWebVO>> loadCourseInfoList() {
        return getSuccessResponseVo(courseInfoWebBiz.loadCourseList());
    }

    /**
     * 课程详情（含章节 → 课时 → 资源）
     */
    @GetMapping("getCourseInfo")
    public ResponseVo<CourseDetailWebVO> getCourseInfo(@RequestParam("courseId") String courseId)
            throws BusinessException {
        return getSuccessResponseVo(courseInfoWebBiz.detail(courseId));
    }

    /**
     * 课程封面（内联图片，前端带 studentToken 以二进制流获取）
     */
    @GetMapping("getCover")
    public ResponseEntity<org.springframework.core.io.Resource> getCover(@RequestParam("resourceId") String resourceId)
            throws BusinessException {
        ResourceFileWebVO cover = courseInfoWebBiz.getCoverFile(resourceId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(cover.getContentType()))
                .body(cover.getResource());
    }

    /**
     * 下载课件（仅限当前学生班级内已开放课程的课件）
     */
    @GetMapping("download")
    public ResponseEntity<org.springframework.core.io.Resource> download(@RequestParam("resourceId") String resourceId)
            throws BusinessException {
        ResourceFileWebVO download = courseInfoWebBiz.getDownloadFile(resourceId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(download.getFileName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .contentType(MediaType.parseMediaType(download.getContentType()))
                .body(download.getResource());
    }

    /**
     * 获取视频播放凭证（播放器无法携带 studentToken 请求头）
     */
    @GetMapping("getPlayTicket")
    public ResponseVo<ResourcePlayWebVO> getPlayTicket(@RequestParam("resourceId") String resourceId)
            throws BusinessException {
        return getSuccessResponseVo(courseInfoWebBiz.createPlayTicket(resourceId));
    }

    /**
     * HLS 播放文件：切片索引 index.m3u8 与分片 segment_xxxxx.ts
     */
    @GetMapping("play/{ticket}/{file:.+}")
    public ResponseEntity<org.springframework.core.io.Resource> playFile(@PathVariable("ticket") String ticket,
                                                                        @PathVariable("file") String file)
            throws BusinessException {
        ResourceFileWebVO playFile = courseInfoWebBiz.getHlsFile(ticket, file);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(playFile.getContentType()))
                .body(playFile.getResource());
    }

    /**
     * 视频流接口：校验播放凭证并支持 HTTP Range，供播放器按需分段拉流
     */
    @GetMapping("stream")
    public StreamingResponseBody stream(@RequestParam("ticket") String ticket,
                                        @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader,
                                        HttpServletResponse response) throws BusinessException {
        ResourceFileWebVO video = courseInfoWebBiz.getPlayFile(ticket);
        org.springframework.core.io.Resource resource = video.getResource();
        MediaType mediaType = MediaType.parseMediaType(video.getContentType());

        long length;
        try {
            length = resource.contentLength();
        } catch (IOException e) {
            throw new BusinessException(ResponseCodeEnum.CODE_500.getCode(), "视频文件读取失败");
        }

        long start = 0;
        long end = length - 1;
        List<HttpRange> ranges = Collections.emptyList();
        if (StringUtils.hasText(rangeHeader)) {
            try {
                ranges = HttpRange.parseRanges(rangeHeader);
            } catch (IllegalArgumentException ignored) {
                // Range 头格式非法时按完整文件返回
            }
        }
        if (!ranges.isEmpty()) {
            HttpRange range = ranges.get(0);
            start = range.getRangeStart(length);
            end = range.getRangeEnd(length);
            response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
            response.setHeader(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + length);
        }
        response.setContentType(mediaType.toString());
        response.setHeader(HttpHeaders.ACCEPT_RANGES, "bytes");
        response.setContentLengthLong(end - start + 1);

        long startPosition = start;
        long count = end - start + 1;
        return outputStream -> {
            try (InputStream inputStream = resource.getInputStream()) {
                inputStream.skipNBytes(startPosition);
                byte[] buffer = new byte[8192];
                long remaining = count;
                while (remaining > 0) {
                    int read = inputStream.read(buffer, 0, (int) Math.min(buffer.length, remaining));
                    if (read == -1) {
                        break;
                    }
                    outputStream.write(buffer, 0, read);
                    remaining -= read;
                }
            }
        };
    }
}
