package com.smart.campus.admin.entity.vo;

/**
 * 管理端头像上传返回
 */
public class AdminAvatarVO {

    /**
     * 头像文件名（通过 /adminProfile/avatar/{fileName} 访问）
     */
    private String avatar;

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
