package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 学生端答卷单题明细（结果页，含正确答案 / 解析）
 */
public class ExamAnswerDetailWebVO {

    /**
     * 答题明细ID
     */
    private String answerId;

    /**
     * 题目ID
     */
    private String questionId;

    /**
     * 题型：1单选 2多选 3判断 4简答
     */
    private Integer questionType;

    /**
     * 大题分组名称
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
     * 本卷该题满分
     */
    private BigDecimal questionScore;

    /**
     * 学生作答
     */
    private String studentAnswer;

    /**
     * 参考答案（简答题批阅完成前不返回）
     */
    private String correctAnswer;

    /**
     * 答案解析（仅批阅完成的简答题返回）
     */
    private String analysis;

    /**
     * 是否正确：1正确 0错误（简答题批阅前为 null）
     */
    private Integer isCorrect;

    /**
     * 本题得分（简答题批阅前为 null）
     */
    private BigDecimal scoreObtained;

    /**
     * 判分方式：1系统自动 2人工批阅
     */
    private Integer gradeType;

    /**
     * 批阅评语（简答题）
     */
    private String teacherComment;

    /**
     * 选项列表（回显用）
     */
    private List<ExamQuestionOptionWebVO> options;

    public String getAnswerId() {
        return answerId;
    }

    public void setAnswerId(String answerId) {
        this.answerId = answerId;
    }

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

    public BigDecimal getQuestionScore() {
        return questionScore;
    }

    public void setQuestionScore(BigDecimal questionScore) {
        this.questionScore = questionScore;
    }

    public String getStudentAnswer() {
        return studentAnswer;
    }

    public void setStudentAnswer(String studentAnswer) {
        this.studentAnswer = studentAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public Integer getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Integer isCorrect) {
        this.isCorrect = isCorrect;
    }

    public BigDecimal getScoreObtained() {
        return scoreObtained;
    }

    public void setScoreObtained(BigDecimal scoreObtained) {
        this.scoreObtained = scoreObtained;
    }

    public Integer getGradeType() {
        return gradeType;
    }

    public void setGradeType(Integer gradeType) {
        this.gradeType = gradeType;
    }

    public String getTeacherComment() {
        return teacherComment;
    }

    public void setTeacherComment(String teacherComment) {
        this.teacherComment = teacherComment;
    }

    public List<ExamQuestionOptionWebVO> getOptions() {
        return options;
    }

    public void setOptions(List<ExamQuestionOptionWebVO> options) {
        this.options = options;
    }
}
