package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * 课程编排整体保存入参：一次性提交某课程的章节、课时与课时资源。
 * 前端新增行使用形如 xxx_draft_yyyy 的临时ID，保存时由后端生成真实ID并重映射引用关系。
 */
public class CourseArrangementSaveDTO {

    /**
     * 课程ID
     */
    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    /**
     * 章节列表（按提交顺序编排）
     */
    private List<ChapterItem> chapters;

    /**
     * 课时列表（按提交顺序编排）
     */
    private List<LessonItem> lessons;

    /**
     * 课时资源列表（按提交顺序编排）
     */
    private List<ResourceItem> resources;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public List<ChapterItem> getChapters() {
        return chapters;
    }

    public void setChapters(List<ChapterItem> chapters) {
        this.chapters = chapters;
    }

    public List<LessonItem> getLessons() {
        return lessons;
    }

    public void setLessons(List<LessonItem> lessons) {
        this.lessons = lessons;
    }

    public List<ResourceItem> getResources() {
        return resources;
    }

    public void setResources(List<ResourceItem> resources) {
        this.resources = resources;
    }

    /**
     * 章节项
     */
    public static class ChapterItem {

        /**
         * 章节ID（草稿ID由后端重新生成）
         */
        private String chapterId;

        /**
         * 章节名称
         */
        private String chapterName;

        /**
         * 章节说明
         */
        private String description;

        /**
         * 章节排序
         */
        private Integer sortOrder;

        public String getChapterId() {
            return chapterId;
        }

        public void setChapterId(String chapterId) {
            this.chapterId = chapterId;
        }

        public String getChapterName() {
            return chapterName;
        }

        public void setChapterName(String chapterName) {
            this.chapterName = chapterName;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }
    }

    /**
     * 课时项
     */
    public static class LessonItem {

        /**
         * 课时ID（草稿ID由后端重新生成）
         */
        private String lessonId;

        /**
         * 所属章节ID（可为草稿ID，后端重映射）
         */
        private String chapterId;

        /**
         * 课时名称
         */
        private String lessonName;

        /**
         * 课时说明
         */
        private String description;

        /**
         * 课时排序
         */
        private Integer sortOrder;

        /**
         * 状态：1启用 0停用
         */
        private Integer status;

        public String getLessonId() {
            return lessonId;
        }

        public void setLessonId(String lessonId) {
            this.lessonId = lessonId;
        }

        public String getChapterId() {
            return chapterId;
        }

        public void setChapterId(String chapterId) {
            this.chapterId = chapterId;
        }

        public String getLessonName() {
            return lessonName;
        }

        public void setLessonName(String lessonName) {
            this.lessonName = lessonName;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }

        public Integer getStatus() {
            return status;
        }

        public void setStatus(Integer status) {
            this.status = status;
        }
    }

    /**
     * 课时资源项
     */
    public static class ResourceItem {

        /**
         * 关联ID（草稿ID由后端重新生成）
         */
        private String id;

        /**
         * 所属课时ID（可为草稿ID，后端重映射）
         */
        private String lessonId;

        /**
         * 资源类型：1视频 2课件 3课后习题
         */
        private Integer resourceType;

        /**
         * 是否主资源：1是 0不是
         */
        private Integer isPrimary;

        /**
         * 资源ID：视频/课件=resource_info.resource_id，课后习题=paper_info.paper_id
         */
        private String resourceId;

        /**
         * 资源排序
         */
        private Integer sortOrder;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getLessonId() {
            return lessonId;
        }

        public void setLessonId(String lessonId) {
            this.lessonId = lessonId;
        }

        public Integer getResourceType() {
            return resourceType;
        }

        public void setResourceType(Integer resourceType) {
            this.resourceType = resourceType;
        }

        public Integer getIsPrimary() {
            return isPrimary;
        }

        public void setIsPrimary(Integer isPrimary) {
            this.isPrimary = isPrimary;
        }

        public String getResourceId() {
            return resourceId;
        }

        public void setResourceId(String resourceId) {
            this.resourceId = resourceId;
        }

        public Integer getSortOrder() {
            return sortOrder;
        }

        public void setSortOrder(Integer sortOrder) {
            this.sortOrder = sortOrder;
        }
    }
}
