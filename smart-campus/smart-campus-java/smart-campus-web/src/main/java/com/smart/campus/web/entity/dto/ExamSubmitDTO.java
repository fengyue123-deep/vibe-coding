package com.smart.campus.web.entity.dto;

import java.util.List;

/**
 * 在线考试提交入参
 * 学生一次性提交整份试卷作答，后端自动判分客观题、标记简答题待人工批阅。
 */
public class ExamSubmitDTO {

    /**
     * 考试ID
     */
    private String examId;

    /**
     * 作答用时（秒，前端计时统计，可为空）
     */
    private Integer durationSeconds;

    /**
     * 答题明细
     */
    private List<ExamAnswerItemDTO> answers;

    public String getExamId() {
        return examId;
    }

    public void setExamId(String examId) {
        this.examId = examId;
    }

    public Integer getDurationSeconds() {
        return durationSeconds;
    }

    public void setDurationSeconds(Integer durationSeconds) {
        this.durationSeconds = durationSeconds;
    }

    public List<ExamAnswerItemDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<ExamAnswerItemDTO> answers) {
        this.answers = answers;
    }
}
