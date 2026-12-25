package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.CourseArrangementSaveDTO;
import com.smart.campus.admin.entity.vo.CourseChapterVO;
import com.smart.campus.admin.entity.vo.CourseLessonVO;
import com.smart.campus.admin.entity.vo.CourseResourceVO;
import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.po.CourseClass;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.po.Student;
import com.smart.campus.entity.po.StudentCourseProgress;
import com.smart.campus.entity.query.CourseChapterQuery;
import com.smart.campus.entity.query.CourseClassQuery;
import com.smart.campus.entity.query.CourseLessonQuery;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.entity.query.StudentCourseProgressQuery;
import com.smart.campus.entity.query.StudentQuery;
import com.smart.campus.enums.MessageTypeEnum;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseClassService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.MessageSendService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.ResourceInfoService;
import com.smart.campus.service.StudentCourseProgressService;
import com.smart.campus.service.StudentLearnLogService;
import com.smart.campus.service.StudentLessonProgressService;
import com.smart.campus.service.StudentService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 课程编排业务编排
 * 章节 → 课时 → 课时资源三级结构整体保存：删除后按提交顺序批量重建，
 * 已存在记录的ID原样保留，草稿ID（含 _draft_）重新生成并重映射引用关系。
 */
@Service
public class CourseArrangementAdminBiz {

    /**
     * 资源类型：视频
     */
    private static final int RESOURCE_TYPE_VIDEO = 1;

    /**
     * 资源类型：课件
     */
    private static final int RESOURCE_TYPE_COURSEWARE = 2;

    /**
     * 资源类型：课后习题
     */
    private static final int RESOURCE_TYPE_HOMEWORK = 3;

    /**
     * 草稿ID标记
     */
    private static final String DRAFT_MARK = "_draft_";

    /**
     * 进度上限
     */
    private static final BigDecimal FULL_PROGRESS = BigDecimal.valueOf(100);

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
    private StudentLessonProgressService studentLessonProgressService;

    @Resource
    private StudentLearnLogService studentLearnLogService;

    @Resource
    private StudentCourseProgressService studentCourseProgressService;

    @Resource
    private CourseClassService courseClassService;

    @Resource
    private StudentService studentService;

    @Resource
    private MessageSendService messageSendService;

    /**
     * 加载课程章节列表
     */
    public List<CourseChapterVO> loadChapterList(String courseId) throws BusinessException {
        requireCourse(courseId);
        CourseChapterQuery query = new CourseChapterQuery();
        query.setCourseId(courseId);
        query.setOrderBy("sort_order asc, create_time asc");
        return courseChapterService.findListByParam(query).stream()
                .map(this::convertChapter)
                .collect(Collectors.toList());
    }

    /**
     * 加载章节下的课时列表
     */
    public List<CourseLessonVO> loadLessonList(String chapterId) {
        CourseLessonQuery query = new CourseLessonQuery();
        query.setChapterId(chapterId);
        query.setOrderBy("sort_order asc, create_time asc");
        return courseLessonService.findListByParam(query).stream()
                .map(this::convertLesson)
                .collect(Collectors.toList());
    }

    /**
     * 加载课时关联的资源列表（联表补全名称 / 时长 / 格式 / 题量等快照）
     */
    public List<CourseResourceVO> loadLessonResourceList(String lessonId) {
        CourseResourceQuery query = new CourseResourceQuery();
        query.setLessonId(lessonId);
        query.setOrderBy("resource_type asc, sort_order asc");
        List<CourseResource> rows = courseResourceService.findListByParam(query);
        if (rows.isEmpty()) {
            return new ArrayList<>();
        }

        List<String> resourceIds = rows.stream()
                .filter(row -> row.getResourceType() != null && row.getResourceType() != RESOURCE_TYPE_HOMEWORK)
                .map(CourseResource::getResourceId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());
        List<String> paperIds = rows.stream()
                .filter(row -> row.getResourceType() != null && row.getResourceType() == RESOURCE_TYPE_HOMEWORK)
                .map(CourseResource::getResourceId)
                .filter(StringUtils::hasText)
                .distinct()
                .collect(Collectors.toList());

        Map<String, ResourceInfo> resourceMap = resourceIds.isEmpty() ? new HashMap<>()
                : resourceInfoService.findListByResourceIds(resourceIds).stream()
                .collect(Collectors.toMap(ResourceInfo::getResourceId, item -> item, (a, b) -> a));
        Map<String, PaperInfo> paperMap = paperIds.isEmpty() ? new HashMap<>()
                : paperInfoService.findListByPaperIds(paperIds).stream()
                .collect(Collectors.toMap(PaperInfo::getPaperId, item -> item, (a, b) -> a));

        return rows.stream()
                .map(row -> convertResource(row, resourceMap.get(row.getResourceId()), paperMap.get(row.getResourceId())))
                .collect(Collectors.toList());
    }

    /**
     * 课程编排整体保存：章节 / 课时按提交顺序批量插入或更新（保留原ID与原创建时间），
     * 仅删除本次被移除的行；资源关联整体重建。被删除课时的学习数据同步清理，避免外键冲突。
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveArrangement(CourseArrangementSaveDTO dto) throws BusinessException {
        CourseInfo course = requireCourse(dto.getCourseId());
        String courseId = course.getCourseId();
        Date now = new Date();

        // 读取现有章节 / 课时：保留原创建时间，并识别本次提交中被移除的行
        CourseChapterQuery chapterQuery = new CourseChapterQuery();
        chapterQuery.setCourseId(courseId);
        List<String> existingChapterIds = new ArrayList<>();
        Map<String, Date> chapterCreateTimeMap = new HashMap<>();
        for (CourseChapter existing : courseChapterService.findListByParam(chapterQuery)) {
            existingChapterIds.add(existing.getChapterId());
            chapterCreateTimeMap.put(existing.getChapterId(), existing.getCreateTime());
        }

        CourseLessonQuery lessonQuery = new CourseLessonQuery();
        lessonQuery.setCourseId(courseId);
        List<String> existingLessonIds = new ArrayList<>();
        Map<String, Date> lessonCreateTimeMap = new HashMap<>();
        for (CourseLesson existing : courseLessonService.findListByParam(lessonQuery)) {
            existingLessonIds.add(existing.getLessonId());
            lessonCreateTimeMap.put(existing.getLessonId(), existing.getCreateTime());
        }

        // 1. 章节：草稿ID生成真实ID，并以提交顺序重排 sortOrder
        List<CourseChapter> chapters = new ArrayList<>();
        Map<String, String> chapterIdMap = new HashMap<>();
        List<CourseArrangementSaveDTO.ChapterItem> chapterItems = nullSafe(dto.getChapters());
        int chapterSort = 0;
        for (CourseArrangementSaveDTO.ChapterItem item : chapterItems) {
            if (item == null || !StringUtils.hasText(item.getChapterName())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "章节名称不能为空");
            }
            String realId = resolveId(item.getChapterId());
            chapterIdMap.put(item.getChapterId(), realId);

            CourseChapter bean = new CourseChapter();
            bean.setChapterId(realId);
            bean.setCourseId(courseId);
            bean.setChapterName(item.getChapterName().trim());
            bean.setDescription(trim(item.getDescription()));
            bean.setSortOrder(++chapterSort);
            bean.setCreateTime(chapterCreateTimeMap.getOrDefault(realId, now));
            bean.setUpdateTime(now);
            chapters.add(bean);
        }

        // 2. 课时：引用章节ID重映射，章节内按提交顺序重排 sortOrder
        List<CourseArrangementSaveDTO.LessonItem> lessonItems = nullSafe(dto.getLessons());
        Map<String, List<CourseArrangementSaveDTO.LessonItem>> lessonGroup = new LinkedHashMap<>();
        for (CourseArrangementSaveDTO.LessonItem item : lessonItems) {
            if (item == null || !StringUtils.hasText(item.getLessonName())) {
                throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课时名称不能为空");
            }
            String chapterId = chapterIdMap.getOrDefault(item.getChapterId(), item.getChapterId());
            if (!chapterIdMap.containsValue(chapterId)) {
                // 引用了已不在本次提交中的章节，跳过该课时，避免悬空外键
                continue;
            }
            lessonGroup.computeIfAbsent(chapterId, key -> new ArrayList<>()).add(item);
        }
        List<CourseLesson> lessons = new ArrayList<>();
        Map<String, String> lessonIdMap = new HashMap<>();
        for (Map.Entry<String, List<CourseArrangementSaveDTO.LessonItem>> entry : lessonGroup.entrySet()) {
            List<CourseArrangementSaveDTO.LessonItem> items = entry.getValue().stream()
                    .sorted(Comparator.comparing(item -> item.getSortOrder() == null ? Integer.MAX_VALUE : item.getSortOrder()))
                    .collect(Collectors.toList());
            int lessonSort = 0;
            for (CourseArrangementSaveDTO.LessonItem item : items) {
                String realId = resolveId(item.getLessonId());
                lessonIdMap.put(item.getLessonId(), realId);

                CourseLesson bean = new CourseLesson();
                bean.setLessonId(realId);
                bean.setCourseId(courseId);
                bean.setChapterId(entry.getKey());
                bean.setLessonName(item.getLessonName().trim());
                bean.setDescription(trim(item.getDescription()));
                bean.setSortOrder(++lessonSort);
                bean.setStatus(item.getStatus() != null && item.getStatus() == 0 ? 0 : 1);
                bean.setCreateTime(lessonCreateTimeMap.getOrDefault(realId, now));
                bean.setUpdateTime(now);
                lessons.add(bean);
            }
        }

        // 3. 资源：引用课时ID重映射，课时+类型内按提交顺序重排 sortOrder
        List<CourseArrangementSaveDTO.ResourceItem> resourceItems = nullSafe(dto.getResources());
        Map<String, List<CourseArrangementSaveDTO.ResourceItem>> resourceGroup = new LinkedHashMap<>();
        for (CourseArrangementSaveDTO.ResourceItem item : resourceItems) {
            if (item == null || !StringUtils.hasText(item.getResourceId()) || item.getResourceType() == null) {
                continue;
            }
            if (item.getResourceType() != RESOURCE_TYPE_VIDEO
                    && item.getResourceType() != RESOURCE_TYPE_COURSEWARE
                    && item.getResourceType() != RESOURCE_TYPE_HOMEWORK) {
                continue;
            }
            String lessonId = lessonIdMap.getOrDefault(item.getLessonId(), item.getLessonId());
            if (!lessonIdMap.containsValue(lessonId)) {
                continue;
            }
            resourceGroup.computeIfAbsent(lessonId + "#" + item.getResourceType(), key -> new ArrayList<>()).add(item);
        }
        List<CourseResource> resources = new ArrayList<>();
        for (Map.Entry<String, List<CourseArrangementSaveDTO.ResourceItem>> entry : resourceGroup.entrySet()) {
            String[] keyParts = entry.getKey().split("#");
            String lessonId = keyParts[0];
            Integer resourceType = Integer.valueOf(keyParts[1]);
            List<CourseArrangementSaveDTO.ResourceItem> items = entry.getValue().stream()
                    .sorted(Comparator.comparing(item -> item.getSortOrder() == null ? Integer.MAX_VALUE : item.getSortOrder()))
                    .collect(Collectors.toList());
            int resourceSort = 0;
            for (CourseArrangementSaveDTO.ResourceItem item : items) {
                CourseResource bean = new CourseResource();
                bean.setId(resolveId(item.getId()));
                bean.setCourseId(courseId);
                bean.setLessonId(lessonId);
                bean.setResourceType(resourceType);
                bean.setIsPrimary(item.getIsPrimary() != null && item.getIsPrimary() == 1 ? 1 : 0);
                bean.setResourceId(item.getResourceId());
                bean.setSortOrder(++resourceSort);
                bean.setCreateTime(now);
                resources.add(bean);
            }
        }

        // 4. 识别本次被移除的章节 / 课时
        Set<String> finalChapterIds = chapters.stream()
                .map(CourseChapter::getChapterId)
                .collect(Collectors.toSet());
        Set<String> finalLessonIds = lessons.stream()
                .map(CourseLesson::getLessonId)
                .collect(Collectors.toSet());
        List<String> removedLessonIds = existingLessonIds.stream()
                .filter(id -> !finalLessonIds.contains(id))
                .collect(Collectors.toList());
        List<String> removedChapterIds = existingChapterIds.stream()
                .filter(id -> !finalChapterIds.contains(id))
                .collect(Collectors.toList());

        // 5. 资源关联无被引用外键，整体清空后重建
        courseResourceService.deleteByCourseId(courseId);

        // 6. 章节与课时批量插入或更新：保留原ID与原创建时间，避免删除被学生引用的课时
        if (!chapters.isEmpty()) {
            courseChapterService.addOrUpdateBatch(chapters);
        }
        if (!lessons.isEmpty()) {
            courseLessonService.addOrUpdateBatch(lessons);
        }

        // 7. 被移除的课时需先清理其学习进度 / 学习记录，再删除课时（student_* 外键约束）
        if (!removedLessonIds.isEmpty()) {
            studentLessonProgressService.deleteByLessonIds(removedLessonIds);
            studentLearnLogService.deleteByLessonIds(removedLessonIds);
            courseLessonService.deleteByLessonIds(removedLessonIds);
        }

        // 8. 删除被移除的章节
        if (!removedChapterIds.isEmpty()) {
            courseChapterService.deleteByChapterIds(removedChapterIds);
        }

        // 9. 插入资源关联
        if (!resources.isEmpty()) {
            courseResourceService.addBatch(resources);
        }

        // 10. 重算受影响学生的课程进度（课时增减后完成比例与学完状态需同步）
        refreshStudentProgress(courseId, now);

        // 11. 刷新课程更新时间
        CourseInfo update = new CourseInfo();
        update.setUpdateTime(now);
        courseInfoService.updateByCourseId(update, courseId);

        // 12. 课程内容更新后向课程关联班级学生下发课程通知
        sendCourseUpdateMessage(course, chapters.size(), lessons.size());
    }

    /**
     * 向课程关联班级学生下发课程内容更新通知
     */
    private void sendCourseUpdateMessage(CourseInfo course, int chapterCount, int lessonCount) {
        if (course == null) {
            return;
        }
        CourseClassQuery classQuery = new CourseClassQuery();
        classQuery.setCourseId(course.getCourseId());
        List<Long> classIds = courseClassService.findListByParam(classQuery).stream()
                .map(CourseClass::getClassId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (classIds.isEmpty()) {
            return;
        }
        StudentQuery studentQuery = new StudentQuery();
        studentQuery.setClassIds(classIds);
        List<Long> receiverIds = studentService.findListByParam(studentQuery).stream()
                .map(Student::getUserId)
                .collect(Collectors.toList());
        if (receiverIds.isEmpty()) {
            return;
        }
        String title = "课程内容更新：" + course.getCourseName();
        String content = "课程《" + course.getCourseName() + "》的课程内容已更新（共 " + chapterCount + " 个章节、"
                + lessonCount + " 个课时），点击查看最新课程内容。";
        messageSendService.sendMessage(MessageTypeEnum.COURSE_NOTICE.getType(), title, content,
                course.getCourseId(), course.getCourseId(), course.getTeacherId(), receiverIds);
    }

    /**
     * 课程编排变更后重算该课程下每个学生的课程进度。
     * 已学完课时数 / 当前总课时数，同步更新学习时长与学完时间。
     */
    private void refreshStudentProgress(String courseId, Date now) {
        StudentCourseProgressQuery query = new StudentCourseProgressQuery();
        query.setCourseId(courseId);
        List<StudentCourseProgress> progressList = studentCourseProgressService.findListByParam(query);
        if (progressList.isEmpty()) {
            return;
        }

        List<Map<String, Object>> pairs = new ArrayList<>(progressList.size());
        for (StudentCourseProgress item : progressList) {
            Map<String, Object> pair = new HashMap<>(4);
            pair.put("studentId", item.getStudentId());
            pair.put("courseId", courseId);
            pairs.add(pair);
        }

        Map<Long, int[]> aggregateMap = new HashMap<>();
        for (Map<String, Object> row : studentLessonProgressService.findAggregateByStudentCoursePairs(pairs)) {
            Object studentId = row.get("studentId");
            if (studentId instanceof Number) {
                aggregateMap.put(((Number) studentId).longValue(),
                        new int[]{toInt(row.get("learnSeconds")), toInt(row.get("completedCount"))});
            }
        }

        int totalLessons = 0;
        for (Map<String, Object> row : courseLessonService.findCountGroupByCourseIds(Collections.singletonList(courseId))) {
            Object total = row.get("total");
            if (total instanceof Number) {
                totalLessons = ((Number) total).intValue();
            }
        }

        List<StudentCourseProgress> updates = new ArrayList<>(progressList.size());
        for (StudentCourseProgress item : progressList) {
            int[] aggregate = aggregateMap.getOrDefault(item.getStudentId(), new int[]{0, 0});
            BigDecimal progress = totalLessons > 0
                    ? BigDecimal.valueOf(aggregate[1] * 100.0 / totalLessons).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;
            if (progress.compareTo(FULL_PROGRESS) > 0) {
                progress = FULL_PROGRESS;
            }

            StudentCourseProgress bean = new StudentCourseProgress();
            bean.setStudentId(item.getStudentId());
            bean.setCourseId(courseId);
            bean.setProgress(progress);
            bean.setLearnSeconds(aggregate[0]);
            bean.setLastLessonId(item.getLastLessonId());
            bean.setStartTime(item.getStartTime());
            bean.setLastStudyTime(item.getLastStudyTime());
            bean.setFinishTime(progress.compareTo(FULL_PROGRESS) >= 0
                    ? (item.getFinishTime() != null ? item.getFinishTime() : now)
                    : null);
            bean.setCreateTime(item.getCreateTime());
            bean.setUpdateTime(now);
            updates.add(bean);
        }
        studentCourseProgressService.refreshBatch(updates);
    }

    private CourseChapterVO convertChapter(CourseChapter po) {
        CourseChapterVO vo = new CourseChapterVO();
        BeanUtils.copyProperties(po, vo);
        return vo;
    }

    private CourseLessonVO convertLesson(CourseLesson po) {
        CourseLessonVO vo = new CourseLessonVO();
        BeanUtils.copyProperties(po, vo);
        return vo;
    }

    private CourseResourceVO convertResource(CourseResource row, ResourceInfo resource, PaperInfo paper) {
        CourseResourceVO vo = new CourseResourceVO();
        BeanUtils.copyProperties(row, vo);
        if (row.getResourceType() != null && row.getResourceType() == RESOURCE_TYPE_HOMEWORK) {
            if (paper != null) {
                vo.setResourceName(paper.getPaperName());
                vo.setQuestionCount(paper.getQuestionCount());
                vo.setTotalScore(paper.getTotalScore());
            }
            return vo;
        }
        if (resource != null) {
            vo.setResourceName(resource.getResourceName());
            vo.setFileExt(resource.getFileExt());
            vo.setFileSize(resource.getFileSize());
            if (row.getResourceType() != null && row.getResourceType() == RESOURCE_TYPE_VIDEO) {
                vo.setDuration(resource.getDuration());
            }
        }
        return vo;
    }

    private CourseInfo requireCourse(String courseId) throws BusinessException {
        if (!StringUtils.hasText(courseId)) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程ID不能为空");
        }
        CourseInfo po = courseInfoService.getByCourseId(courseId);
        if (po == null) {
            throw new BusinessException(ResponseCodeEnum.CODE_600.getCode(), "课程不存在");
        }
        return po;
    }

    /**
     * 草稿ID（null 或含 _draft_）生成真实UUID，否则原样保留
     */
    private String resolveId(String id) {
        if (isDraft(id)) {
            return newId();
        }
        return id;
    }

    private boolean isDraft(String id) {
        return !StringUtils.hasText(id) || id.contains(DRAFT_MARK);
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private String newId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    private int toInt(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private <T> List<T> nullSafe(List<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
