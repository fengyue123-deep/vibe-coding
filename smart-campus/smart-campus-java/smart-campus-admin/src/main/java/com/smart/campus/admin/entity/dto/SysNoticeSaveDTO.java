package com.smart.campus.admin.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 系统公告写操作入参（新增 / 修改共用）
 * noticeId 仅在修改时必填；targetIds 仅在发布范围为指定班级 / 指定专业时传值。
 */
public class SysNoticeSaveDTO {

    /**
     * 公告ID
     */
    private String noticeId;

    /**
     * 公告标题
     */
    @NotBlank(message = "公告标题不能为空")
    private String noticeTitle;

    /**
     * 公告正文（富文本）
     */
    @NotBlank(message = "公告正文不能为空")
    private String noticeContent;

    /**
     * 发布范围：1全部用户 2学生 3指定班级 4指定专业
     */
    @NotNull(message = "发布范围不能为空")
    private Integer publishScope;

    /**
     * 发布目标ID集合：发布范围为3时传班级ID，为4时传专业ID
     */
    private List<Long> targetIds;

    /**
     * 状态：1已发布 0未发布
     */
    private Integer status;

    public String getNoticeId() {
        return noticeId;
    }

    public void setNoticeId(String noticeId) {
        this.noticeId = noticeId;
    }

    public String getNoticeTitle() {
        return noticeTitle;
    }

    public void setNoticeTitle(String noticeTitle) {
        this.noticeTitle = noticeTitle;
    }

    public String getNoticeContent() {
        return noticeContent;
    }

    public void setNoticeContent(String noticeContent) {
        this.noticeContent = noticeContent;
    }

    public Integer getPublishScope() {
        return publishScope;
    }

    public void setPublishScope(Integer publishScope) {
        this.publishScope = publishScope;
    }

    public List<Long> getTargetIds() {
        return targetIds;
    }

    public void setTargetIds(List<Long> targetIds) {
        this.targetIds = targetIds;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
