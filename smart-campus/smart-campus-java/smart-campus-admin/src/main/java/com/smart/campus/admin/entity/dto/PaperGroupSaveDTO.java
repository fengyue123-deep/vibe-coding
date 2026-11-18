package com.smart.campus.admin.entity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

/**
 * 试卷题目分组写操作入参（大题）
 */
public class PaperGroupSaveDTO {

    /**
     * 分组名称，如：选择题 / 判断题 / 简答题
     */
    @NotBlank(message = "分组名称不能为空")
    private String groupName;

    /**
     * 组内题目（按提交顺序编排）
     */
    @Valid
    private List<PaperQuestionSaveDTO> questions;

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public List<PaperQuestionSaveDTO> getQuestions() {
        return questions;
    }

    public void setQuestions(List<PaperQuestionSaveDTO> questions) {
        this.questions = questions;
    }
}
