package com.smart.campus.admin.biz;

import com.smart.campus.admin.entity.dto.CourseArrangementSaveDTO;
import com.smart.campus.admin.entity.vo.CourseChapterVO;
import com.smart.campus.admin.entity.vo.CourseLessonVO;
import com.smart.campus.admin.entity.vo.CourseResourceVO;
import com.smart.campus.entity.po.CourseChapter;
import com.smart.campus.entity.po.CourseInfo;
import com.smart.campus.entity.po.CourseLesson;
import com.smart.campus.entity.po.CourseResource;
import com.smart.campus.entity.po.PaperInfo;
import com.smart.campus.entity.po.ResourceInfo;
import com.smart.campus.entity.query.CourseChapterQuery;
import com.smart.campus.entity.query.CourseLessonQuery;
import com.smart.campus.entity.query.CourseResourceQuery;
import com.smart.campus.enums.ResponseCodeEnum;
import com.smart.campus.exception.BusinessException;
import com.smart.campus.service.CourseChapterService;
import com.smart.campus.service.CourseInfoService;
import com.smart.campus.service.CourseLessonService;
import com.smart.campus.service.CourseResourceService;
import com.smart.campus.service.PaperInfoService;
import com.smart.campus.service.ResourceInfoService;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
     * 课程编排整体保存：删除旧结构后按提交顺序批量重建
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveArrangement(CourseArrangementSaveDTO dto) throws BusinessException {
        CourseInfo course = requireCourse(dto.getCourseId());
        String courseId = course.getCourseId();
        Date now = new Date();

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
            bean.setCreateTime(now);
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
                bean.setCreateTime(now);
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

        // 4. 删除旧结构（资源 → 课时 → 章节，满足表间外键）
        courseResourceService.deleteByCourseId(courseId);
        courseLessonService.deleteByCourseId(courseId);
        courseChapterService.deleteByCourseId(courseId);

        // 5. 按层级批量插入
        if (!chapters.isEmpty()) {
            courseChapterService.addBatch(chapters);
        }
        if (!lessons.isEmpty()) {
            courseLessonService.addBatch(lessons);
        }
        if (!resources.isEmpty()) {
            courseResourceService.addBatch(resources);
        }

        // 6. 刷新课程更新时间
        CourseInfo update = new CourseInfo();
        update.setUpdateTime(now);
        courseInfoService.updateByCourseId(update, courseId);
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

    private <T> List<T> nullSafe(List<T> list) {
        return list == null ? new ArrayList<>() : list;
    }
}
