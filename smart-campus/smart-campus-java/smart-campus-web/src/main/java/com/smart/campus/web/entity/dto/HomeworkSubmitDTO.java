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
     * 是否重做：true 时覆盖该课后习题的历史提交，否则重复提交将被拒绝
     */
    private Boolean redo;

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

    public Boolean getRedo() {
        return redo;
    }

    public void setRedo(Boolean redo) {
        this.redo = redo;
    }

    public List<ExamAnswerItemDTO> getAnswers() {
        return answers;
    }

    public void setAnswers(List<ExamAnswerItemDTO> answers) {
        this.answers = answers;
    }
}
