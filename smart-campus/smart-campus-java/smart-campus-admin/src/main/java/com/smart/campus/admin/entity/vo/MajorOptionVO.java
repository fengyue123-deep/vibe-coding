package com.smart.campus.admin.entity.vo;

/**
 * 专业下拉选项视图对象
 * 供公告发布范围选择专业时使用。
 */
public class MajorOptionVO {

    /**
     * 专业ID
     */
    private Long majorId;

    /**
     * 专业名称
     */
    private String majorName;

    public MajorOptionVO() {
    }

    public MajorOptionVO(Long majorId, String majorName) {
        this.majorId = majorId;
        this.majorName = majorName;
    }

    public Long getMajorId() {
        return majorId;
    }

    public void setMajorId(Long majorId) {
        this.majorId = majorId;
    }

    public String getMajorName() {
        return majorName;
    }

    public void setMajorName(String majorName) {
        this.majorName = majorName;
    }
}
