package com.smart.campus.web.biz;

import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.PaperSubmit;
import com.smart.campus.entity.po.PaperSubmitResult;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.po.StudentLessonProgress;
import com.smart.campus.entity.po.SysUser;
import com.smart.campus.entity.query.CourseChapterQuery;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.CourseLessonQuery;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.entity.query.PaperSubmitQuery;
import com.smart.campus.entity.query.StudentCourseProgressQuery;
import com.smart.campus.entity.query.StudentLessonProgressQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.PaperSubmitResultService;
import com.smart.campus.service.PaperSubmitService;
import com.smart.campus.service.ResourceInfoService;
import com.smart.campus.service.StudentCourseProgressService;
import com.smart.campus.service.StudentLessonProgressService;
import com.smart.campus.service.StudentService;
import com.smart.campus.service.SysUserService;
import com.smart.campus.utils.RedisUtils;
import com.smart.campus.web.component.ResourceFileComponent;
import com.smart.campus.web.context.StudentLoginContext;
import com.smart.campus.web.entity.vo.CourseChapterWebVO;
import com.smart.campus.web.entity.vo.CourseDetailWebVO;
import com.smart.campus.web.entity.vo.CourseInfoWebVO;
import com.smart.campus.web.entity.vo.CourseLessonWebVO;
import com.smart.campus.web.entity.vo.CourseResourceWebVO;
import com.smart.campus.web.entity.vo.ResourceFileWebVO;
import com.smart.campus.web.entity.vo.ResourcePlayWebVO;
import jakarta.annotation.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 学生端课程业务编排
 * 课程范围：当前登录学生的班级 → course_class 关联 → course_info。
 * 学习进度取自学时 / 课程学习进度表，由学习上报定时落库维护。
 */
@Service
public class CourseInfoWebBiz {

    /**
     * 课程状态：启用
     */
    private static final int COURSE_STATUS_ENABLED = 1;

    /**
     * 录制状态：录制完成（录制中的课程不向学生开放）
     */
    private static final int RECORD_STATUS_COMPLETED = 1;

    /**
     * 课时状态：启用
     */
    private static final int LESSON_STATUS_ENABLED = 1;

    /**
     * 资源类型：视频
     */
    private static final int RESOURCE_TYPE_VIDEO = 1;

    /**
     * 资源类型：课件
     */
    private static final int RESOURCE_TYPE_DOC = 2;

    /**
     * 资源类型：课后习题
     */
    private static final int RESOURCE_TYPE_QUESTION = 3;

    /**
     * 主资源标识
     */
    private static final int PRIMARY_FLAG = 1;

    /**
     * 提交类型：课后习题
     */
    private static final int SUBMIT_TYPE_HOMEWORK = 2;

    /**
     * 提交状态：已提交待批阅 / 批阅完成
     */
    private static final int SUBMIT_STATUS_PENDING = 1;
    private static final int SUBMIT_STATUS_FINISHED = 2;

    /**
     * 节点类型：文件
     */
    private static final int NODE_FILE = 2;

    /**
     * 资源状态：上传成功（处理完成）
     */
    private static final int RESOURCE_STATUS_SUCCESS = 3;

    /**
     * 视频播放凭证 Redis 前缀：播放器无法携带 studentToken 请求头，用短期凭证换取视频流
     */
    private static final String PLAY_TICKET_PREFIX = "smart-campus:course:play:";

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

    @Resource
    private StudentService studentService;

    @Resource
    private CourseClassService courseClassService;

    @Resource
    private CourseInfoService courseInfoService;

    @Resource
    private CourseChapterService courseChapterService;

    @Resource
    private CourseLessonService courseLessonService;

    @Resource
    private CourseResourceService courseResourceService;

    @Resource
    private ResourceInfoService resourceInfoService;

    @Resource
    private PaperInfoService paperInfoService;

    @Resource
    private PaperSubmitService paperSubmitService;

    @Resource
    private PaperSubmitResultService paperSubmitResultService;

    @Resource
    private SysUserService sysUserService;

    @Resource
    private ResourceFileComponent resourceFileComponent;

    @Resource
    private StudentCourseProgressService studentCourseProgressService;

    @Resource
    private StudentLessonProgressService studentLessonProgressService;

    @Resource
    private RedisUtils redisUtils;

    /**
     * 学生课程列表：当前班级关联的有效课程
     */
    public List<CourseInfoWebVO> loadCourseList() {
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            return new ArrayList<>();
        }

        List<String> courseIds = loadClassCourseIds(student.getClassId());
        if (courseIds.isEmpty()) {
            return new ArrayList<>();
        }

        List<CourseInfo> courseList = courseInfoService.findListByCourseIds(courseIds).stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == COURSE_STATUS_ENABLED)
                .filter(item -> item.getRecordStatus() != null
                        && item.getRecordStatus() == RECORD_STATUS_COMPLETED)
                .sorted(Comparator
                        .comparing(CourseInfo::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(CourseInfo::getCreateTime, Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
        if (courseList.isEmpty()) {
            return new ArrayList<>();
        }

        Map<String, Integer> chapterCountMap = toCountMap(
                courseChapterService.findCountGroupByCourseIds(courseIds));
        Map<String, Integer> lessonCountMap = toCountMap(
                courseLessonService.findCountGroupByCourseIds(courseIds));
        Map<Long, String> teacherNameMap = loadTeacherNameMap(courseList.stream()
                .map(CourseInfo::getTeacherId).collect(Collectors.toList()));
        Map<String, StudentCourseProgress> courseProgressMap = loadCourseProgressMap(userId);

        List<CourseInfoWebVO> voList = new ArrayList<>();
        for (CourseInfo po : courseList) {
            CourseInfoWebVO vo = new CourseInfoWebVO();
            fillBaseCourseInfo(vo, po, teacherNameMap.get(po.getTeacherId()));
            vo.setChapterCount(chapterCountMap.getOrDefault(po.getCourseId(), 0));
            vo.setLessonCount(lessonCountMap.getOrDefault(po.getCourseId(), 0));
            StudentCourseProgress progressPo = courseProgressMap.get(po.getCourseId());
            vo.setProgress(roundProgress(progressPo == null ? null : progressPo.getProgress()));
            vo.setLearnHours(calcLearnHours(progressPo == null ? null : progressPo.getLearnSeconds()));
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 课程详情：校验课程属于当前学生班级，组装章节 → 课时 → 资源
     */
    public CourseDetailWebVO detail(String courseId) throws BusinessException {
        if (!StringUtils.hasText(courseId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程ID不能为空");
        }
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级，暂无法查看课程");
        }
        if (!loadClassCourseIds(student.getClassId()).contains(courseId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权查看该课程");
        }

        CourseInfo po = courseInfoService.getByCourseId(courseId);
        if (po == null || po.getStatus() == null || po.getStatus() != COURSE_STATUS_ENABLED) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程不存在或已下架");
        }
        if (po.getRecordStatus() == null || po.getRecordStatus() != RECORD_STATUS_COMPLETED) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程正在录制中，暂未开放学习");
        }

        CourseDetailWebVO vo = new CourseDetailWebVO();
        Long teacherId = po.getTeacherId();
        String teacherName = teacherId == null
                ? null
                : loadTeacherNameMap(List.of(teacherId)).get(teacherId);
        fillBaseCourseInfo(vo, po, teacherName);

        List<CourseChapter> chapters = courseChapterService.findListByParam(chapterQuery(courseId)).stream()
                .sorted(Comparator.comparing(CourseChapter::getSortOrder,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        List<CourseLesson> lessons = courseLessonService.findListByParam(lessonQuery(courseId)).stream()
                .filter(item -> item.getStatus() == null || item.getStatus() == LESSON_STATUS_ENABLED)
                .sorted(Comparator.comparing(CourseLesson::getSortOrder,
                        Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());
        List<CourseResource> resources = courseResourceService.findListByParam(resourceQuery(courseId)).stream()
                .sorted(Comparator.comparing(CourseResource::getSortOrder,
                                Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(CourseResource::getResourceType,
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .collect(Collectors.toList());

        Map<String, ResourceInfo> resourceInfoMap = loadResourceInfoMap(resources);
        Map<String, PaperInfo> paperMap = loadPaperMap(resources);
        // 当前学生课后习题提交状态：用于学习页区分 未作答 / 待批阅 / 已完成
        Map<String, PaperSubmit> homeworkSubmitMap = loadHomeworkSubmitMap(userId);
        Map<String, PaperSubmitResult> homeworkResultMap = loadHomeworkResultMap(homeworkSubmitMap);
        Map<String, List<CourseResource>> resourceGroup = resources.stream()
                .filter(item -> StringUtils.hasText(item.getLessonId()))
                .collect(Collectors.groupingBy(CourseResource::getLessonId));
        Map<String, StudentLessonProgress> lessonProgressMap = loadLessonProgressMap(userId, courseId);

        Map<String, List<CourseLessonWebVO>> lessonGroup = new HashMap<>();
        for (CourseLesson lesson : lessons) {
            CourseLessonWebVO lessonVO = new CourseLessonWebVO();
            lessonVO.setLessonId(lesson.getLessonId());
            lessonVO.setLessonName(lesson.getLessonName());
            lessonVO.setDescription(lesson.getDescription());
            lessonVO.setSortOrder(lesson.getSortOrder());

            List<CourseResourceWebVO> resourceVOList = new ArrayList<>();
            for (CourseResource resource : resourceGroup.getOrDefault(lesson.getLessonId(), new ArrayList<>())) {
                CourseResourceWebVO resourceVO = convertResource(resource,
                        resourceInfoMap.get(resource.getResourceId()),
                        paperMap.get(resource.getResourceId()));
                applyHomeworkStatus(resourceVO, homeworkSubmitMap.get(resource.getId()), homeworkResultMap);
                resourceVOList.add(resourceVO);
            }
            lessonVO.setResources(resourceVOList);

            StudentLessonProgress lessonProgress = lessonProgressMap.get(lesson.getLessonId());
            int progress = roundProgress(lessonProgress == null ? null : lessonProgress.getProgress());
            lessonVO.setProgress(progress);
            lessonVO.setCompleted(progress >= 100
                    || (lessonProgress != null && lessonProgress.getCompleted() != null
                    && lessonProgress.getCompleted() == 1));
            lessonVO.setLastPosition(lessonProgress == null || lessonProgress.getLastPosition() == null
                    ? 0 : lessonProgress.getLastPosition());
            lessonVO.setDuration(calcLessonDuration(resourceVOList));
            lessonGroup.computeIfAbsent(lesson.getChapterId(), key -> new ArrayList<>()).add(lessonVO);
        }

        List<CourseChapterWebVO> chapterVOList = new ArrayList<>();
        for (CourseChapter chapter : chapters) {
            CourseChapterWebVO chapterVO = new CourseChapterWebVO();
            chapterVO.setChapterId(chapter.getChapterId());
            chapterVO.setChapterName(chapter.getChapterName());
            chapterVO.setDescription(chapter.getDescription());
            chapterVO.setSortOrder(chapter.getSortOrder());
            List<CourseLessonWebVO> chapterLessons =
                    lessonGroup.getOrDefault(chapter.getChapterId(), new ArrayList<>());
            chapterVO.setLessons(chapterLessons);
            chapterVO.setProgress(avgProgress(chapterLessons));
            chapterVOList.add(chapterVO);
        }

        StudentCourseProgress courseProgress =
                studentCourseProgressService.getByStudentIdAndCourseId(userId, courseId);
        vo.setChapterCount(chapterVOList.size());
        vo.setLessonCount(lessons.size());
        vo.setProgress(roundProgress(courseProgress == null ? null : courseProgress.getProgress()));
        vo.setLearnHours(calcLearnHours(courseProgress == null ? null : courseProgress.getLearnSeconds()));
        vo.setChapters(chapterVOList);
        return vo;
    }

    /**
     * 读取课程封面：封面所属课程必须在当前学生班级范围内
     */
    public ResourceFileWebVO getCoverFile(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "封面ID不能为空");
        }
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级");
        }
        List<String> classCourseIds = loadClassCourseIds(student.getClassId());
        boolean allowed = !classCourseIds.isEmpty()
                && courseInfoService.findListByCourseIds(classCourseIds).stream()
                .anyMatch(item -> resourceId.equals(item.getCoverResourceId())
                        && item.getStatus() != null && item.getStatus() == COURSE_STATUS_ENABLED
                        && item.getRecordStatus() != null && item.getRecordStatus() == RECORD_STATUS_COMPLETED);
        if (!allowed) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "无权查看该封面");
        }

        ResourceInfo info = resourceInfoService.getByResourceId(resourceId);
        if (info == null || !StringUtils.hasText(info.getCoverPath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "课程封面不存在");
        }
        Path path = resourceFileComponent.resolveFile(info.getCoverPath());
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "课程封面不存在");
        }
        String fileName = path.getFileName().toString();
        return new ResourceFileWebVO(new FileSystemResource(path), fileName, resolveImageContentType(fileName));
    }

    /**
     * 课件下载：课件必须属于当前学生班级内已开放的课程
     */
    public ResourceFileWebVO getDownloadFile(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课件ID不能为空");
        }
        checkCourseResourceAllowed(resourceId, RESOURCE_TYPE_DOC, "无权下载该课件");
        ResourceInfo info = resourceInfoService.getByResourceId(resourceId);
        // 课件在 resource_info 中的类型为 3文档 / 4压缩包 等，与 course_resource 的「2课件」不是同一套枚举，故只校验为文件节点
        if (info == null || info.getNodeType() == null || info.getNodeType() != NODE_FILE) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课件不存在");
        }
        if (info.getStatus() == null || info.getStatus() != RESOURCE_STATUS_SUCCESS
                || !StringUtils.hasText(info.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课件文件不存在");
        }
        Path path = resourceFileComponent.resolveFile(info.getResourcePath());
        if (path == null || !Files.exists(path)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "课件文件不存在");
        }
        String fileName = StringUtils.hasText(info.getOriginalName())
                ? info.getOriginalName() : info.getResourceName();
        String contentType = StringUtils.hasText(info.getMimeType())
                ? info.getMimeType() : "application/octet-stream";
        return new ResourceFileWebVO(new FileSystemResource(path), fileName, contentType);
    }

    /**
     * 校验资源挂载在当前学生班级内已开放的课程下（课程级 / 课时级均可）
     */
    private void checkCourseResourceAllowed(String resourceId, int resourceType, String deniedMessage)
            throws BusinessException {
        Long userId = StudentLoginContext.getUserId();
        Student student = studentService.getByUserId(userId);
        if (student == null || student.getClassId() == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), "当前账号未绑定班级");
        }
        List<String> classCourseIds = loadClassCourseIds(student.getClassId());
        if (classCourseIds.isEmpty()) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), deniedMessage);
        }
        Set<String> allowedCourseIds = courseInfoService.findListByCourseIds(classCourseIds).stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == COURSE_STATUS_ENABLED)
                .filter(item -> item.getRecordStatus() != null
                        && item.getRecordStatus() == RECORD_STATUS_COMPLETED)
                .map(CourseInfo::getCourseId)
                .collect(Collectors.toSet());
        CourseResourceQuery resourceQuery = new CourseResourceQuery();
        resourceQuery.setResourceId(resourceId);
        resourceQuery.setResourceType(resourceType);
        boolean allowed = !allowedCourseIds.isEmpty()
                && courseResourceService.findListByParam(resourceQuery).stream()
                .anyMatch(item -> allowedCourseIds.contains(item.getCourseId()));
        if (!allowed) {
            throw new BusinessException(ResponseCodeEnum.CODE_403.getCode(), deniedMessage);
        }
    }

    /**
     * 创建视频播放凭证：视频必须属于当前学生班级内已开放的课程，且已处理完成
     */
    public ResourcePlayWebVO createPlayTicket(String resourceId) throws BusinessException {
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "视频ID不能为空");
        }
        checkCourseResourceAllowed(resourceId, RESOURCE_TYPE_VIDEO, "无权观看该视频");

        ResourceInfo info = resourceInfoService.getByResourceId(resourceId);
        if (info == null || info.getNodeType() == null || info.getNodeType() != NODE_FILE
                || !Integer.valueOf(RESOURCE_TYPE_VIDEO).equals(info.getResourceType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "视频不存在");
        }
        if (info.getStatus() == null || info.getStatus() != RESOURCE_STATUS_SUCCESS
                || !StringUtils.hasText(info.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "视频尚未处理完成，请稍后再试");
        }
        Path path = requirePlayPath(info);

        String ticket = UUID.randomUUID().toString().replace("-", "");
        redisUtils.set(PLAY_TICKET_PREFIX + ticket, resourceId, PLAY_TICKET_TTL);

        ResourcePlayWebVO vo = new ResourcePlayWebVO();
        vo.setTicket(ticket);
        // 处理完成的视频会在文件同目录生成 HLS 索引，存在则优先走切片播放
        vo.setHls(Files.exists(path.getParent().resolve(HLS_PLAYLIST_NAME)));
        return vo;
    }

    /**
     * 根据播放凭证取原始视频文件（HLS 不可用时的兜底播放）
     */
    public ResourceFileWebVO getPlayFile(String ticket) throws BusinessException {
        ResourceInfo info = requirePlayResource(ticket);
        Path path = requirePlayPath(info);
        String fileName = StringUtils.hasText(info.getOriginalName())
                ? info.getOriginalName() : info.getResourceName();
        return new ResourceFileWebVO(new FileSystemResource(path), fileName, resolveVideoContentType(info));
    }

    /**
     * 根据播放凭证取 HLS 切片索引或分片文件
     */
    public ResourceFileWebVO getHlsFile(String ticket, String fileName) throws BusinessException {
        ResourceInfo info = requirePlayResource(ticket);
        Path videoPath = requirePlayPath(info);
        // 仅允许索引与规则命名的分片，避免路径穿越
        if (!isHlsFileName(fileName)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放文件不存在");
        }
        Path dir = videoPath.getParent();
        Path filePath = dir == null ? null : dir.resolve(fileName).normalize();
        if (filePath == null || !filePath.startsWith(dir) || !Files.exists(filePath)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放文件不存在");
        }
        String contentType = HLS_PLAYLIST_NAME.equals(fileName)
                ? HLS_PLAYLIST_CONTENT_TYPE : HLS_SEGMENT_CONTENT_TYPE;
        return new ResourceFileWebVO(new FileSystemResource(filePath), fileName, contentType);
    }

    /**
     * 播放凭证 → 视频资源，凭证非法 / 过期或文件未就绪时拒绝访问
     */
    private ResourceInfo requirePlayResource(String ticket) throws BusinessException {
        if (!StringUtils.hasText(ticket)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放凭证无效或已过期，请重新打开视频");
        }
        String resourceId = redisUtils.get(PLAY_TICKET_PREFIX + ticket);
        if (!StringUtils.hasText(resourceId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "播放凭证无效或已过期，请重新打开视频");
        }
        ResourceInfo info = resourceInfoService.getByResourceId(resourceId);
        if (info == null || info.getNodeType() == null || info.getNodeType() != NODE_FILE
                || !Integer.valueOf(RESOURCE_TYPE_VIDEO).equals(info.getResourceType())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "视频不存在");
        }
        if (info.getStatus() == null || info.getStatus() != RESOURCE_STATUS_SUCCESS
                || !StringUtils.hasText(info.getResourcePath())) {
            throw new BusinessException(ResponseCodeEnum.CODE_404.getCode(), "视频文件不存在");
        }
        return info;
    }

    /**
     * 解析视频文件物理路径，文件缺失时拒绝访问
     */
    private Path requirePlayPath(ResourceInfo info) throws BusinessException {
        Path path = resourceFileComponent.resolveFile(info.getResourcePath());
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
    private String resolveVideoContentType(ResourceInfo info) {
        String mimeType = info.getMimeType();
        if (StringUtils.hasText(mimeType) && mimeType.startsWith("video/")) {
            return mimeType;
        }
        String ext = info.getFileExt() == null ? "" : info.getFileExt().toLowerCase();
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
     * 封面图片 MIME 类型（按扩展名兜底）
     */
    private String resolveImageContentType(String fileName) {
        String lower = fileName == null ? "" : fileName.toLowerCase();
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        return "image/jpeg";
    }

    /**
     * 当前班级关联的全部课程ID（去重）
     */
    private List<String> loadClassCourseIds(Long classId) {
        CourseClassQuery query = new CourseClassQuery();
        query.setClassId(classId);
        return courseClassService.findListByParam(query).stream()
                .map(CourseClass::getCourseId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 填充课程基础字段（列表与详情共用）
     */
    private void fillBaseCourseInfo(CourseInfoWebVO vo, CourseInfo po, String teacherName) {
        vo.setCourseId(po.getCourseId());
        vo.setCourseName(po.getCourseName());
        vo.setCourseType(po.getCourseType());
        vo.setTeacherName(teacherName);
        vo.setCoverResourceId(po.getCoverResourceId());
        vo.setDescription(po.getDescription());
        vo.setCredit(po.getCredit());
        vo.setTotalHours(po.getTotalHours());
    }

    private void fillBaseCourseInfo(CourseDetailWebVO vo, CourseInfo po, String teacherName) {
        vo.setCourseId(po.getCourseId());
        vo.setCourseName(po.getCourseName());
        vo.setCourseType(po.getCourseType());
        vo.setTeacherName(teacherName);
        vo.setCoverResourceId(po.getCoverResourceId());
        vo.setDescription(po.getDescription());
        vo.setCredit(po.getCredit());
        vo.setTotalHours(po.getTotalHours());
    }

    private CourseChapterQuery chapterQuery(String courseId) {
        CourseChapterQuery query = new CourseChapterQuery();
        query.setCourseId(courseId);
        return query;
    }

    private CourseLessonQuery lessonQuery(String courseId) {
        CourseLessonQuery query = new CourseLessonQuery();
        query.setCourseId(courseId);
        return query;
    }

    private CourseResourceQuery resourceQuery(String courseId) {
        CourseResourceQuery query = new CourseResourceQuery();
        query.setCourseId(courseId);
        return query;
    }

    /**
     * 批量加载资源快照（仅 resource_info 内的视频 / 课件，课后习题走 paper_info 不在此处）
     */
    private Map<String, ResourceInfo> loadResourceInfoMap(List<CourseResource> resources) {
        List<String> resourceIds = resources.stream()
                .map(CourseResource::getResourceId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ResourceInfo> map = new HashMap<>();
        if (resourceIds.isEmpty()) {
            return map;
        }
        for (ResourceInfo info : resourceInfoService.findListByResourceIds(resourceIds)) {
            map.put(info.getResourceId(), info);
        }
        return map;
    }

    /**
     * 批量加载课后习题试卷快照（仅 resourceType=3，resource_id 即 paper_id）
     */
    private Map<String, PaperInfo> loadPaperMap(List<CourseResource> resources) {
        List<String> paperIds = resources.stream()
                .filter(item -> item.getResourceType() != null
                        && item.getResourceType() == RESOURCE_TYPE_QUESTION)
                .map(CourseResource::getResourceId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        Map<String, PaperInfo> map = new HashMap<>();
        if (paperIds.isEmpty()) {
            return map;
        }
        for (PaperInfo paper : paperInfoService.findListByPaperIds(paperIds)) {
            map.put(paper.getPaperId(), paper);
        }
        return map;
    }

    /**
     * 当前学生课后习题提交记录：course_resource_id → submit（仅已提交待批阅 / 批阅完成）
     */
    private Map<String, PaperSubmit> loadHomeworkSubmitMap(Long studentId) {
        PaperSubmitQuery query = new PaperSubmitQuery();
        query.setStudentId(studentId);
        query.setSubmitType(SUBMIT_TYPE_HOMEWORK);
        Map<String, PaperSubmit> map = new HashMap<>();
        for (PaperSubmit submit : paperSubmitService.findListByParam(query)) {
            if (StringUtils.hasText(submit.getCourseResourceId())
                    && submit.getStatus() != null && submit.getStatus() >= SUBMIT_STATUS_PENDING) {
                map.put(submit.getCourseResourceId(), submit);
            }
        }
        return map;
    }

    /**
     * 批阅完成的课后习题成绩：submit_id → result（批量查询）
     */
    private Map<String, PaperSubmitResult> loadHomeworkResultMap(Map<String, PaperSubmit> submitMap) {
        List<String> submitIds = submitMap.values().stream()
                .filter(item -> item.getStatus() != null && item.getStatus() == SUBMIT_STATUS_FINISHED)
                .map(PaperSubmit::getSubmitId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        Map<String, PaperSubmitResult> map = new HashMap<>();
        if (submitIds.isEmpty()) {
            return map;
        }
        for (PaperSubmitResult result : paperSubmitResultService.findListBySubmitIds(submitIds)) {
            map.put(result.getSubmitId(), result);
        }
        return map;
    }

    /**
     * 回填课后习题作答状态与得分（非课后习题资源忽略）
     */
    private void applyHomeworkStatus(CourseResourceWebVO vo, PaperSubmit submit,
                                     Map<String, PaperSubmitResult> resultMap) {
        if (vo.getResourceType() == null || vo.getResourceType() != RESOURCE_TYPE_QUESTION || submit == null) {
            return;
        }
        vo.setHomeworkStatus(submit.getStatus());
        if (submit.getStatus() != null && submit.getStatus() == SUBMIT_STATUS_FINISHED) {
            PaperSubmitResult result = resultMap.get(submit.getSubmitId());
            vo.setHomeworkScore(result == null ? null : result.getScore());
        }
    }

    private CourseResourceWebVO convertResource(CourseResource resource, ResourceInfo info, PaperInfo paper) {
        CourseResourceWebVO vo = new CourseResourceWebVO();
        vo.setId(resource.getId());
        vo.setResourceType(resource.getResourceType());
        vo.setIsPrimary(resource.getIsPrimary());
        vo.setResourceId(resource.getResourceId());
        if (info != null) {
            vo.setResourceName(info.getResourceName());
            vo.setDuration(info.getDuration());
            vo.setFileExt(info.getFileExt());
            vo.setFileSize(info.getFileSize());
        } else if (paper != null) {
            // 课后习题走 paper_info，名称 / 题数 / 总分取自试卷快照
            vo.setResourceName(paper.getPaperName());
            vo.setQuestionCount(paper.getQuestionCount());
            vo.setTotalScore(paper.getTotalScore());
        } else {
            vo.setResourceName(defaultResourceName(resource.getResourceType()));
        }
        return vo;
    }

    private String defaultResourceName(Integer resourceType) {
        if (resourceType == null) {
            return "学习资源";
        }
        switch (resourceType) {
            case RESOURCE_TYPE_VIDEO:
                return "课程视频";
            case RESOURCE_TYPE_DOC:
                return "课程课件";
            case RESOURCE_TYPE_QUESTION:
                return "课后习题";
            default:
                return "学习资源";
        }
    }

    /**
     * 课时时长：优先主视频资源，其次任意视频资源
     */
    private int calcLessonDuration(List<CourseResourceWebVO> resources) {
        Integer primary = null;
        Integer anyVideo = null;
        for (CourseResourceWebVO resource : resources) {
            if (resource.getResourceType() == null || resource.getResourceType() != RESOURCE_TYPE_VIDEO) {
                continue;
            }
            if (resource.getDuration() == null) {
                continue;
            }
            if (anyVideo == null) {
                anyVideo = resource.getDuration();
            }
            if (resource.getIsPrimary() != null && resource.getIsPrimary() == PRIMARY_FLAG) {
                primary = resource.getDuration();
                break;
            }
        }
        if (primary != null) {
            return primary;
        }
        return anyVideo == null ? 0 : anyVideo;
    }

    /**
     * 章节进度：课时进度均值
     */
    private int avgProgress(List<CourseLessonWebVO> lessons) {
        if (lessons.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (CourseLessonWebVO lesson : lessons) {
            total += lesson.getProgress() == null ? 0 : lesson.getProgress();
        }
        return Math.round((float) total / lessons.size());
    }

    /**
     * 已学时长：累计学习秒数换算为小时，保留 1 位小数
     */
    private BigDecimal calcLearnHours(Integer learnSeconds) {
        if (learnSeconds == null || learnSeconds <= 0) {
            return BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
        }
        return BigDecimal.valueOf(learnSeconds)
                .divide(BigDecimal.valueOf(3600), 1, RoundingMode.HALF_UP);
    }

    /**
     * 进度百分比四舍五入取整，并限制在 0-100
     */
    private int roundProgress(BigDecimal progress) {
        if (progress == null) {
            return 0;
        }
        int value = progress.setScale(0, RoundingMode.HALF_UP).intValue();
        return Math.max(0, Math.min(100, value));
    }

    /**
     * 当前学生的课程进度映射（一次查询）
     */
    private Map<String, StudentCourseProgress> loadCourseProgressMap(Long studentId) {
        StudentCourseProgressQuery query = new StudentCourseProgressQuery();
        query.setStudentId(studentId);
        Map<String, StudentCourseProgress> map = new HashMap<>();
        for (StudentCourseProgress progress : studentCourseProgressService.findListByParam(query)) {
            map.put(progress.getCourseId(), progress);
        }
        return map;
    }

    /**
     * 当前学生在指定课程下的课时进度映射（一次查询）
     */
    private Map<String, StudentLessonProgress> loadLessonProgressMap(Long studentId, String courseId) {
        StudentLessonProgressQuery query = new StudentLessonProgressQuery();
        query.setStudentId(studentId);
        query.setCourseId(courseId);
        Map<String, StudentLessonProgress> map = new HashMap<>();
        for (StudentLessonProgress progress : studentLessonProgressService.findListByParam(query)) {
            map.put(progress.getLessonId(), progress);
        }
        return map;
    }

    /**
     * 教师ID → 姓名 映射（批量查询，避免 N+1）
     */
    private Map<Long, String> loadTeacherNameMap(List<Long> teacherIds) {
        Map<Long, String> map = new HashMap<>();
        Set<Long> distinctIds = teacherIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (distinctIds.isEmpty()) {
            return map;
        }
        for (SysUser user : sysUserService.findListByUserIds(new ArrayList<>(distinctIds))) {
            map.put(user.getUserId(), user.getRealName());
        }
        return map;
    }

    /**
     * 分组统计结果 List<Map> 转为 courseId → count 映射
     */
    private Map<String, Integer> toCountMap(List<Map<String, Object>> rows) {
        Map<String, Integer> map = new HashMap<>();
        for (Map<String, Object> row : rows) {
            Object courseId = row.get("courseId");
            Object total = row.get("total");
            if (courseId != null && total instanceof Number) {
                map.put(String.valueOf(courseId), ((Number) total).intValue());
            }
        }
        return map;
    }
}
