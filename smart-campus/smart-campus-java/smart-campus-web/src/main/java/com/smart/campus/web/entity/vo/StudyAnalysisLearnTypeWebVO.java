package com.smart.campus.web.entity.vo;

import java.math.BigDecimal;

/**
 * 学生端学习分析 - 学习类型偏好视图对象
 * 按学习日志中的学习类型聚合学习时长并计算占比。
 */
public class StudyAnalysisLearnTypeWebVO {

    /**
     * 学习类型：1视频 2课件 3课后习题 4其他
     */
    private Integer learnType;

    /**
     * 学习类型名称
     */
    private String typeName;

    /**
     * 累计学习时长（秒）
     */
    private Integer learnSeconds;

    /**
     * 累计学习时长（小时，保留 1 位小数）
     */
    private BigDecimal learnHours;

    /**
     * 学习时长占比（0-100 整数）
     */
    private Integer percent;

    public Integer getLearnType() {
        return learnType;
    }

    public void setLearnType(Integer learnType) {
        this.learnType = learnType;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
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

    public Integer getPercent() {
        return percent;
    }

    public void setPercent(Integer percent) {
        this.percent = percent;
    }
}
