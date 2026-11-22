package com.smart.campus.admin.entity.vo;

import java.math.BigDecimal;

/**
 * 试卷下拉选项视图对象
 * 供考试表单选择考试试卷使用。
 */
public class PaperOptionVO {

    /**
     * 试卷ID
     */
    private String paperId;

    /**
     * 试卷名称
     */
    private String paperName;

    /**
     * 试卷总分
     */
    private BigDecimal totalScore;

    /**
     * 考试时长（分钟，0表示不限时）
     */
    private Integer duration;

    /**
     * 及格分（0表示不设）
     */
    private BigDecimal passScore;

    public PaperOptionVO() {
    }

    public PaperOptionVO(String paperId, String paperName, BigDecimal totalScore, Integer duration, BigDecimal passScore) {
        this.paperId = paperId;
        this.paperName = paperName;
        this.totalScore = totalScore;
        this.duration = duration;
        this.passScore = passScore;
    }

    public String getPaperId() {
        return paperId;
    }

    public void setPaperId(String paperId) {
        this.paperId = paperId;
    }

    public String getPaperName() {
        return paperName;
    }

    public void setPaperName(String paperName) {
        this.paperName = paperName;
    }

    public BigDecimal getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(BigDecimal totalScore) {
        this.totalScore = totalScore;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public BigDecimal getPassScore() {
        return passScore;
    }

    public void setPassScore(BigDecimal passScore) {
        this.passScore = passScore;
    }
}
