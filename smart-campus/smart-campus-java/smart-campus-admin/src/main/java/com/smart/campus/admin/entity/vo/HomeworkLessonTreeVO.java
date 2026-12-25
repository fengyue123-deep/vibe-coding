package com.smart.campus.admin.entity.vo;

import java.util.ArrayList;
import java.util.List;

/**
 * 课时节点视图（管理端课后习题批改树）
 */
public class HomeworkLessonTreeVO {

    /**
     * 课时ID
     */
    private String lessonId;

    /**
     * 课时名称
     */
    private String lessonName;

    /**
     * 是否包含课后习题
     */
    private Boolean hasHomework;

    /**
     * 课时下挂的课后习题列表
     */
    private List<HomeworkItemVO> homeworks = new ArrayList<>();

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

    public Boolean getHasHomework() {
        return hasHomework;
    }

    public void setHasHomework(Boolean hasHomework) {
        this.hasHomework = hasHomework;
    }

    public List<HomeworkItemVO> getHomeworks() {
        return homeworks;
    }

    public void setHomeworks(List<HomeworkItemVO> homeworks) {
        this.homeworks = homeworks;
    }
}
