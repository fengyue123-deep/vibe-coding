package com.smart.campus.admin.entity.dto;

import java.util.List;

/**
 * 题目ID集合入参（批量查询题目详情）
 */
public class QuestionIdsDTO {

    /**
     * 题目ID集合
     */
    private List<String> questionIds;

    public List<String> getQuestionIds() {
        return questionIds;
    }

    public void setQuestionIds(List<String> questionIds) {
        this.questionIds = questionIds;
    }
}
