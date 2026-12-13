package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;

/**
 * 学生端课时资源视图对象
 * 资源关联记录 + resource_info 快照（名称、时长、扩展名、文件大小）；
 * 课后习题额外携带试卷快照（题数、总分）。
 */
public class CourseResourceWebVO {

    /**
     * 主键(UUID)
     */
    private String id;

    /**
     * 资源类型：1视频 2课件 3课后习题
     */
    private Integer resourceType;

    /**
     * 是否是主资源1:是 0:不是
     */
    private Integer isPrimary;

    /**
     * 资源ID：视频/课件=resource_info.resource_id，课后习题=paper_info.paper_id
     */
    private String resourceId;

    /**
     * 资源名称（快照，缺失时按类型兜底）
     */
    private String resourceName;

    /**
     * 视频时长（秒，快照）
     */
    private Integer duration;

    /**
     * 文件扩展名（快照）
     */
    private String fileExt;

    /**
     * 文件大小（字节，快照）
     */
    private Long fileSize;

    /**
     * 课后习题题目数（快照，仅资源类型=3）
     */
    private Integer questionCount;

    /**
     * 课后习题总分（快照，仅资源类型=3）
     */
    private BigDecimal totalScore;

    /**
     * 课后习题当前学生提交状态：1待批阅 2批阅完成（null 未作答，仅资源类型=3）
     */
    private Integer homeworkStatus;

    /**
     * 课后习题最终得分（批阅完成时有值，仅资源类型=3）
     */
    private BigDecimal homeworkScore;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getResourceName() {
        return resourceName;
    }

    public void setResourceName(String resourceName) {
        this.resourceName = resourceName;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getFileExt() {
        return fileExt;
    }

    public void setFileExt(String fileExt) {
        this.fileExt = fileExt;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Integer getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(Integer questionCount) {
        this.questionCount = questionCount;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getHomeworkStatus() {
        return homeworkStatus;
    }

    public void setHomeworkStatus(Integer homeworkStatus) {
        this.homeworkStatus = homeworkStatus;
    }

    public BigDecimal getHomeworkScore() {
        return homeworkScore;
    }

    public void setHomeworkScore(BigDecimal homeworkScore) {
        this.homeworkScore = homeworkScore;
    }
}
