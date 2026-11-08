package com.smart.campus.admin.entity.vo;

/**
 * 管理后台图片验证码
 */
public class AdminCaptchaVO {

    /**
     * 验证码标识，登录时回传
     */
    private String captchaKey;

    /**
     * 验证码图片（data:image/png;base64）
     */
    private String captchaImage;

    public String getCaptchaKey() {
        return captchaKey;
    }

    public void setCaptchaKey(String captchaKey) {
        this.captchaKey = captchaKey;
    }

    public String getCaptchaImage() {
        return captchaImage;
    }

    public void setCaptchaImage(String captchaImage) {
        this.captchaImage = captchaImage;
    }
}
