package com.smart.campus.admin.entity.vo;

/**
 * 资源上传人下拉选项
 * 用于资源选择弹窗按上传人筛选，仅返回用户ID与展示名称。
 */
public class ResourceUploaderOptionVO {

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 上传人展示名称
     */
    private String realName;

    public ResourceUploaderOptionVO() {
    }

    public ResourceUploaderOptionVO(Long userId, String realName) {
        this.userId = userId;
        this.realName = realName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }
}
