package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * 习题写操作入参（新增 / 修改 / 删除 / 详情共用）
 * questionId 仅修改 / 删除 / 详情时必填。
 */
public class QuestionSaveDTO {

    /**
     * 题目ID
     */
    private String questionId;

    /**
     * 题目类型：1单选题 2多选题 3判断题 4简答题
     */
    @NotNull(message = "题目类型不能为空")
    private Integer questionType;

    /**
     * 题干内容
     */
    @NotBlank(message = "题干内容不能为空")
    private String questionContent;

    /**
     * 参考答案：客观题由后端按正确选项自动生成，判断 / 简答由前端提交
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
     * 默认分值
     */
    private BigDecimal defaultScore;

    /**
     * 知识点 / 标签，多个用英文逗号分隔
     */
    private String knowledgePoint;

    /**
     * 状态：1正常 0停用
     */
    private Integer status;

    /**
     * 排序权重
     */
    private Integer sortOrder;

    /**
     * 选项列表（仅单选题、多选题使用）
     */
    private List<QuestionOptionSaveDTO> options;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public List<QuestionOptionSaveDTO> getOptions() {
        return options;
    }

    public void setOptions(List<QuestionOptionSaveDTO> options) {
        this.options = options;
    }
}
