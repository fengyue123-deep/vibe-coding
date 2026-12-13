package com.smart.campus.web.entity.dto;

import java.util.List;

/**
 * 课后习题提交入参
 * 学生一次性提交整份习题作答，后端自动判分客观题、标记简答题待人工批阅。
 */
public class HomeworkSubmitDTO {

    /**
     * 课后习题资源ID（course_resource.id，resource_type=3）
     */
    private String courseResourceId;

    /**
     * 作答用时（秒，前端计时统计，可为空）
     */
    private Integer durationSeconds;

    /**
     * 答题明细
     */
    private List<ExamAnswerItemDTO> answers;

    public String getCourseResourceId() {
        return courseResourceId;
    }

    public void setCourseResourceId(String courseResourceId) {
        this.courseResourceId = courseResourceId;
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
