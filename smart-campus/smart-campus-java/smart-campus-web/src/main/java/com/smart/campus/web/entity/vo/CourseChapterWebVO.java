package com.smart.campus.web.entity.vo;

import java.util.List;

/**
 * 学生端课程章节视图对象（含课时列表）
 */
public class CourseChapterWebVO {

    /**
     * 章节ID(UUID)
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

    /**
     * 章节进度（mock，取课时进度均值）
     */
    private Integer progress;

    /**
     * 课时列表
     */
    private List<CourseLessonWebVO> lessons;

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

    public Integer getProgress() {
        return progress;
    }

    public void setProgress(Integer progress) {
        this.progress = progress;
    }

    public List<CourseLessonWebVO> getLessons() {
        return lessons;
    }

    public void setLessons(List<CourseLessonWebVO> lessons) {
        this.lessons = lessons;
    }
}
