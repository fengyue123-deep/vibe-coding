package com.smart.campus.admin.entity.vo;

import java.util.List;

/**
 * 试卷题目分组返回视图对象（大题）
 */
public class PaperGroupVO {

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 组内题目（按题号升序）
     */
    private List<PaperQuestionVO> questions;

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public List<PaperQuestionVO> getQuestions() {
        return questions;
    }

    public void setQuestions(List<PaperQuestionVO> questions) {
        this.questions = questions;
    }
}
