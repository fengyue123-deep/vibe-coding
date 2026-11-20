package com.smart.campus.admin.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 课时资源视图对象
 * 关联记录本身之外，Biz 会按资源类型联表 resource_info / paper_info 补全只读快照：
 * 视频 resourceName/duration；课件 resourceName/fileExt/fileSize；习题 resourceName/questionCount/totalScore。
 */
public class CourseResourceVO {

    /**
     * 主键(UUID)
     */
    private String id;

    /**
     * 课程ID（course_info.course_id）
     */
    private String courseId;

    /**
     * 所属课时ID
     */
    private String lessonId;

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
     * 资源排序
     */
    private Integer sortOrder;

    /**
     * 资源名称（快照）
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
     * 题目数量（课后习题快照）
     */
    private Integer questionCount;

    /**
     * 试卷总分（课后习题快照）
     */
    private BigDecimal totalScore;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
