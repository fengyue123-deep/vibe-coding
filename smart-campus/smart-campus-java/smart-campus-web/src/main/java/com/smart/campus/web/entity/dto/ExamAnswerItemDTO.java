package com.smart.campus.web.entity.dto;

/**
 * 学生答题项（考试提交时单题作答）
 */
public class ExamAnswerItemDTO {

    /**
     * 题目ID
     */
    private String questionId;

    /**
     * 学生作答内容：
     * 选择存选项标识（A / A,C，多选逗号分隔）；判断存 正确/错误；简答存文本
     */
    private String studentAnswer;

    public String getQuestionId() {
        return questionId;
    }

    public void setQuestionId(String questionId) {
        this.questionId = questionId;
    }

    public String getStudentAnswer() {
        return studentAnswer;
    }

    public void setStudentAnswer(String studentAnswer) {
        this.studentAnswer = studentAnswer;
    }
}
