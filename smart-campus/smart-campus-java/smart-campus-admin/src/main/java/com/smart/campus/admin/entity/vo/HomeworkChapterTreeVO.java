package com.smart.campus.admin.entity.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 章节节点视图（管理端课后习题批改树）
 */
public class HomeworkChapterTreeVO {

    /**
     * 章节ID
     */
    private String chapterId;

    /**
     * 章节名称
     */
    private String chapterName;

    /**
     * 是否包含课后习题（任一下属课时含课后习题）
     */
    private Boolean hasHomework;

    /**
     * 章节下的课时列表
     */
    private List<HomeworkLessonTreeVO> lessons = new ArrayList<>();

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

    public Boolean getHasHomework() {
        return hasHomework;
    }

    public void setHasHomework(Boolean hasHomework) {
        this.hasHomework = hasHomework;
    }

    public List<HomeworkLessonTreeVO> getLessons() {
        return lessons;
    }

    public void setLessons(List<HomeworkLessonTreeVO> lessons) {
        this.lessons = lessons;
    }
}
