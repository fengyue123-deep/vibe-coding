package com.smart.campus.web.entity.vo;

/**
 * 学习计划可选章节视图对象
 */
public class StudyPlanChapterOptionWebVO {

    /**
     * 章节ID
     */
    private String chapterId;

    /**
     * 章节名称
     */
    private String chapterName;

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
}
