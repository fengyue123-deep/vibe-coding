package com.smart.campus.web.entity.vo;

/**
 * 学生端头像上传返回
 */
public class StudentAvatarWebVO {

    /**
     * 头像文件名（通过 /studentProfile/avatar/{fileName} 访问）
     */
    private String avatar;

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
