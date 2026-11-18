package com.smart.campus.admin.entity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

/**
 * 试卷写操作入参（新增 / 修改 / 删除 / 详情共用）
 * paperId 仅修改 / 删除 / 详情时必填。
 */
public class PaperSaveDTO {

    /**
     * 试卷ID
     */
    private String paperId;

    /**
     * 试卷名称
     */
    @NotBlank(message = "试卷名称不能为空")
    private String paperName;

    /**
     * 试卷类型：1课后习题 2考试试卷
     */
    @NotNull(message = "试卷类型不能为空")
    private Integer paperType;

    /**
     * 试卷说明 / 做题要求
     */
    private String description;

    /**
     * 考试时长（分钟，0表示不限时；仅考试试卷使用）
     */
    private Integer duration;

    /**
     * 及格分（0表示不设；仅考试试卷使用）
     */
    private BigDecimal passScore;

    /**
     * 状态：1正常 0停用
     */
    private Integer status;

    /**
     * 题目分组（大题），按提交顺序编排
     */
    @Valid
    private List<PaperGroupSaveDTO> groups;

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

    public Integer getPaperType() {
        return paperType;
    }

    public void setPaperType(Integer paperType) {
        this.paperType = paperType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<PaperGroupSaveDTO> getGroups() {
        return groups;
    }

    public void setGroups(List<PaperGroupSaveDTO> groups) {
        this.groups = groups;
    }
}
