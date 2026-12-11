package com.smart.campus.web.entity.dto;

/**
 * 学习上报缓冲消息
 * 上报入参经校验、规范化后序列化写入 Redis 队列，由定时任务批量落库。
 * 时间以毫秒时间戳存储，避免 JSON 序列化时区歧义。
 */
public class StudyReportMessage {

    /**
     * 学生ID（student.user_id）
     */
    private Long studentId;

    /**
     * 课程ID
     */
    private String courseId;

    /**
     * 课时ID
     */
    private String lessonId;

    /**
     * 学习资源ID
     */
    private String resourceId;

    /**
     * 学习类型：1视频 2课件 3课后习题 4其他
     */
    private Integer learnType;

    /**
     * 本次学习时长（秒）
     */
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
     * 课时进度百分比（0-100）
     */
    private Integer progress;

    /**
     * 本次学习开始时间（毫秒时间戳）
     */
    private Long startTimeMillis;

    /**
     * 本次学习结束时间（毫秒时间戳）
     */
    private Long endTimeMillis;

    /**
     * 学习客户端IP
     */
    private String ip;

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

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

    public Long getStartTimeMillis() {
        return startTimeMillis;
    }

    public void setStartTimeMillis(Long startTimeMillis) {
        this.startTimeMillis = startTimeMillis;
    }

    public Long getEndTimeMillis() {
        return endTimeMillis;
    }

    public void setEndTimeMillis(Long endTimeMillis) {
        this.endTimeMillis = endTimeMillis;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}
