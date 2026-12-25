package com.smart.campus.web.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 学生端学习分析视图对象
 * 汇总学习概览指标、近 7 天学习时长、课程学习进度、考试成绩与学习类型偏好。
 */
public class StudyAnalysisWebVO {

    /**
     * 累计学习时长（秒）
     */
    private Integer totalLearnSeconds;

    /**
     * 累计学习时长（小时，保留 1 位小数）
     */
    private BigDecimal totalLearnHours;

    /**
     * 平均考试成绩（已批阅完成的考试）
     */
    private BigDecimal avgExamScore;

    /**
     * 已完成课程数
     */
    private Integer completedCourseCount;

    /**
     * 进行中课程数
     */
    private Integer studyingCourseCount;

    /**
     * 课程总数
     */
    private Integer courseCount;

    /**
     * 连续学习天数
     */
    private Integer continuousDays;

    /**
     * 累计学习天数
     */
    private Integer totalStudyDays;

    /**
     * 首次开始学习时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date firstStudyTime;

    /**
     * 最近学习时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastStudyTime;

    /**
     * 近 7 天累计学习时长（小时，保留 1 位小数）
     */
    private BigDecimal recentWeekLearnHours;

    /**
     * 近 7 天每日学习时长（按日期升序，含无学习记录日期）
     */
    private List<StudyAnalysisDailyWebVO> weekLearnList;

    /**
     * 课程学习进度列表
     */
    private List<StudyAnalysisCourseWebVO> courseProgressList;

    /**
     * 考试成绩列表（按提交时间倒序）
     */
    private List<StudyAnalysisExamWebVO> examScoreList;

    /**
     * 学习类型偏好分布
     */
    private List<StudyAnalysisLearnTypeWebVO> learnTypeList;

    public Integer getTotalLearnSeconds() {
        return totalLearnSeconds;
    }

    public void setTotalLearnSeconds(Integer totalLearnSeconds) {
        this.totalLearnSeconds = totalLearnSeconds;
    }

    public BigDecimal getTotalLearnHours() {
        return totalLearnHours;
    }

    public void setTotalLearnHours(BigDecimal totalLearnHours) {
        this.totalLearnHours = totalLearnHours;
    }

    public BigDecimal getAvgExamScore() {
        return avgExamScore;
    }

    public void setAvgExamScore(BigDecimal avgExamScore) {
        this.avgExamScore = avgExamScore;
    }

    public Integer getCompletedCourseCount() {
        return completedCourseCount;
    }

    public void setCompletedCourseCount(Integer completedCourseCount) {
        this.completedCourseCount = completedCourseCount;
    }

    public Integer getStudyingCourseCount() {
        return studyingCourseCount;
    }

    public void setStudyingCourseCount(Integer studyingCourseCount) {
        this.studyingCourseCount = studyingCourseCount;
    }

    public Integer getCourseCount() {
        return courseCount;
    }

    public void setCourseCount(Integer courseCount) {
        this.courseCount = courseCount;
    }

    public Integer getContinuousDays() {
        return continuousDays;
    }

    public void setContinuousDays(Integer continuousDays) {
        this.continuousDays = continuousDays;
    }

    public Integer getTotalStudyDays() {
        return totalStudyDays;
    }

    public void setTotalStudyDays(Integer totalStudyDays) {
        this.totalStudyDays = totalStudyDays;
    }

    public Date getFirstStudyTime() {
        return firstStudyTime;
    }

    public void setFirstStudyTime(Date firstStudyTime) {
        this.firstStudyTime = firstStudyTime;
    }

    public Date getLastStudyTime() {
        return lastStudyTime;
    }

    public void setLastStudyTime(Date lastStudyTime) {
        this.lastStudyTime = lastStudyTime;
    }

    public BigDecimal getRecentWeekLearnHours() {
        return recentWeekLearnHours;
    }

    public void setRecentWeekLearnHours(BigDecimal recentWeekLearnHours) {
        this.recentWeekLearnHours = recentWeekLearnHours;
    }

    public List<StudyAnalysisDailyWebVO> getWeekLearnList() {
        return weekLearnList;
    }

    public void setWeekLearnList(List<StudyAnalysisDailyWebVO> weekLearnList) {
        this.weekLearnList = weekLearnList;
    }

    public List<StudyAnalysisCourseWebVO> getCourseProgressList() {
        return courseProgressList;
    }

    public void setCourseProgressList(List<StudyAnalysisCourseWebVO> courseProgressList) {
        this.courseProgressList = courseProgressList;
    }

    public List<StudyAnalysisExamWebVO> getExamScoreList() {
        return examScoreList;
    }

    public void setExamScoreList(List<StudyAnalysisExamWebVO> examScoreList) {
        this.examScoreList = examScoreList;
    }

    public List<StudyAnalysisLearnTypeWebVO> getLearnTypeList() {
        return learnTypeList;
    }

    public void setLearnTypeList(List<StudyAnalysisLearnTypeWebVO> learnTypeList) {
        this.learnTypeList = learnTypeList;
    }
}
