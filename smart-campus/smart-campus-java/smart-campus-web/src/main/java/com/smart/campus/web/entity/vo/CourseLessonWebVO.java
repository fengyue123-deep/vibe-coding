package com.smart.campus.web.entity.vo;

import java.util.List;

/**
 * 学生端课时视图对象（含课时资源）
 */
public class CourseLessonWebVO {

    /**
     * 课时ID(UUID)
     */
    private String lessonId;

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
     * 课时进度（0-100，取自学时学习进度）
     */
    private Integer progress;

    /**
     * 是否已学完（进度达到 100）
     */
    private Boolean completed;

    /**
     * 课时时长（秒，取主视频资源时长，无视频则为 0）
     */
    private Integer duration;

    /**
     * 视频最后播放位置（秒），用于课时续播
     */
    private Integer lastPosition;

    /**
     * 课时资源列表
     */
    private List<CourseResourceWebVO> resources;

    public String getLessonId() {
        return lessonId;
    }

    public void setLessonId(String lessonId) {
        this.lessonId = lessonId;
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

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public void setCompleted(Boolean completed) {
        this.completed = completed;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getLastPosition() {
        return lastPosition;
    }

    public void setLastPosition(Integer lastPosition) {
        this.lastPosition = lastPosition;
    }

    public List<CourseResourceWebVO> getResources() {
        return resources;
    }

    public void setResources(List<CourseResourceWebVO> resources) {
        this.resources = resources;
    }
}
