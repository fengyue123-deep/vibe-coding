package com.smart.campus.admin.entity.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 试卷题目返回视图对象
 * 在组卷明细基础上冗余题目内容与选项，供试卷预览一次性渲染，避免前端逐题请求。
 */
public class PaperQuestionVO {

    /**
     * 组卷明细ID
     */
    private String paperQuestionId;

    /**
     * 题目ID
     */
    private String questionId;

    /**
     * 组内题号（从1开始）
     */
    private Integer questionNo;

    /**
     * 本卷该题分值
     */
    private BigDecimal score;

    /**
     * 卷内全局排序
     */
    private Integer sortOrder;

    /**
     * 分组名称
     */
    private String groupName;

    /**
     * 题目类型：1单选题 2多选题 3判断题 4简答题
     */
    private Integer questionType;

    /**
     * 题干内容
     */
    private String questionContent;

    /**
     * 参考答案
     */
    private String answer;

    /**
     * 答案解析
     */
    private String analysis;

    /**
     * 难度：1简单 2中等 3困难
     */
    private Integer difficulty;

    /**
     * 题库默认分值
     */
    private BigDecimal defaultScore;

    /**
     * 知识点 / 标签
     */
    private String knowledgePoint;

    /**
     * 选项列表（仅单选题、多选题）
     */
    private List<QuestionOptionVO> options;

    public String getPaperQuestionId() {
        return paperQuestionId;
    }

    public void setPaperQuestionId(String paperQuestionId) {
        this.paperQuestionId = paperQuestionId;
    }

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public Integer getQuestionNo() {
        return questionNo;
    }

    public void setQuestionNo(Integer questionNo) {
        this.questionNo = questionNo;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getGroupName() {
        return groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public Integer getQuestionType() {
        return questionType;
    }

    public void setQuestionType(Integer questionType) {
        this.questionType = questionType;
    }

    public String getQuestionContent() {
        return questionContent;
    }

    public void setQuestionContent(String questionContent) {
        this.questionContent = questionContent;
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public Integer getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }

    public BigDecimal getDefaultScore() {
        return defaultScore;
    }

    public void setDefaultScore(BigDecimal defaultScore) {
        this.defaultScore = defaultScore;
    }

    public String getKnowledgePoint() {
        return knowledgePoint;
    }

    public void setKnowledgePoint(String knowledgePoint) {
        this.knowledgePoint = knowledgePoint;
    }

    public List<QuestionOptionVO> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOptionVO> options) {
        this.options = options;
    }
}
