package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;

/**
 * 学生端学习分析 - 单日学习时长视图对象
 */
public class StudyAnalysisDailyWebVO {

    /**
     * 学习日期（yyyy-MM-dd）
     */
    private String date;

    /**
     * 星期标签（周一 ~ 周日）
     */
    private String weekday;

    /**
     * 当日学习时长（秒）
     */
    private Integer learnSeconds;

    /**
     * 当日学习时长（小时，保留 1 位小数）
     */
    private BigDecimal learnHours;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public Integer getLearnSeconds() {
        return learnSeconds;
    }

    public void setLearnSeconds(Integer learnSeconds) {
        this.learnSeconds = learnSeconds;
    }

    public BigDecimal getLearnHours() {
        return learnHours;
    }

    public void setLearnHours(BigDecimal learnHours) {
        this.learnHours = learnHours;
    }
}
