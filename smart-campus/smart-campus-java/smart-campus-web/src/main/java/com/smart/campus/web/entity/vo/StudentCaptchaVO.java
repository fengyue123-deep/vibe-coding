package com.smart.campus.web.entity.vo;

/**
 * 学生登录验证码返回
 * captchaImage 为带 data:image 前缀的 base64 字符串，前端可直接用于 img src。
 */
public class StudentCaptchaVO {

    /**
     * 验证码唯一标识（登录时回传）
     */
    private String captchaKey;

    /**
     * 验证码图片（base64）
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
