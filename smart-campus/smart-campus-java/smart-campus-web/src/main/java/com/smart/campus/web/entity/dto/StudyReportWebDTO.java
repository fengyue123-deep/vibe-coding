package com.smart.campus.web.entity.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * 学生学习行为上报入参
 * 前端播放器按固定间隔上报：本次学习时长、视频起止位置、视频总时长与进度。
 */
public class StudyReportWebDTO {

    /**
     * 课程ID（必填）
     */
    @NotBlank(message = "课程ID不能为空")
    private String courseId;

    /**
     * 课时ID；课程级学习（如课程级课件）可为空
     */
    private String lessonId;

    /**
     * 学习资源ID；视频学习时为播放的视频资源ID
     */
    private String resourceId;

    /**
     * 学习类型：1视频 2课件 3课后习题 4其他
     */
    @NotNull(message = "学习类型不能为空")
    @Min(value = 1, message = "学习类型不合法")
    @Max(value = 4, message = "学习类型不合法")
    private Integer learnType;

    /**
     * 本次学习时长（秒）
     */
    @NotNull(message = "学习时长不能为空")
    @Min(value = 0, message = "学习时长不合法")
    private Integer duration;

    /**
     * 本次播放起始位置（秒）
     */
    private Integer startPosition;

    /**
     * 本次播放结束位置（秒）
     */
    private Integer endPosition;

    /**
     * 视频总时长（秒）
     */
    private Integer videoDuration;

    /**
     * 课时进度百分比（0-100），视频以服务端按时长计算为准
     */
    @Min(value = 0, message = "学习进度不合法")
    @Max(value = 100, message = "学习进度不合法")
    private Integer progress;

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getLessonId() {
        return lessonId;
    }

    public void setLessonId(String lessonId) {
        this.lessonId = lessonId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public void setResourceId(String resourceId) {
        this.resourceId = resourceId;
    }

    public Integer getLearnType() {
        return learnType;
    }

    public void setLearnType(Integer learnType) {
        this.learnType = learnType;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public Integer getStartPosition() {
        return startPosition;
    }

    public void setStartPosition(Integer startPosition) {
        this.startPosition = startPosition;
    }

    public Integer getEndPosition() {
        return endPosition;
    }

    public void setEndPosition(Integer endPosition) {
        this.endPosition = endPosition;
    }

    public Integer getVideoDuration() {
        return videoDuration;
    }

    public void setVideoDuration(Integer videoDuration) {
        this.videoDuration = videoDuration;
    }

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }
}
