package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生端考试题目（作答中，不含正确答案与解析）
 */
public class ExamQuestionWebVO {

    /**
     * 题目ID
     */
    private String questionId;

    /**
     * 题型：1单选 2多选 3判断 4简答
     */
    private Integer questionType;

    /**
     * 大题分组名称（同组题目连续展示）
     */
    private String groupName;

    /**
     * 题号（组内顺序）
     */
    private Integer questionNo;

    /**
     * 题干内容
     */
    private String questionContent;

    /**
     * 本卷该题分值
     */
    private BigDecimal score;

    /**
     * 选项列表（简答题为空）
     */
    private List<ExamQuestionOptionWebVO> options;

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public Integer getQuestionType() {
        return questionType;
    }

    public void setQuestionType(Integer questionType) {
        this.questionType = questionType;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Integer getQuestionNo() {
        return questionNo;
    }

    public void setQuestionNo(Integer questionNo) {
        this.questionNo = questionNo;
    }

    public String getQuestionContent() {
        return questionContent;
    }

    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public List<ExamQuestionOptionWebVO> getOptions() {
        return options;
    }

    public void setOptions(List<ExamQuestionOptionWebVO> options) {
        this.options = options;
    }
}
