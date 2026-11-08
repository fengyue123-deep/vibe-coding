package com.smart.campus.component;

import com.smart.campus.enums.LoginTokenTypeEnum;
import com.smart.campus.utils.RedisUtils;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 业务层 Redis 操作
 * 承载登录 token、图片验证码等带业务语义的 Redis 读写，底层统一走 RedisUtils。
 */
@Component
public class RedisComponent {

    /**
     * 图片验证码前缀
     */
    private static final String CAPTCHA_PREFIX = "smart-campus:captcha:";

    /**
     * 图片验证码有效期：5 分钟
     */
    private static final Duration CAPTCHA_EXPIRE = Duration.ofMinutes(5);

    @Resource
    private RedisUtils redisUtils;

    /**
     * 保存登录 token，值为登录用户 ID
     */
    public void saveLoginToken(LoginTokenTypeEnum type, String token, Long userId) {
        redisUtils.set(type.getTokenPrefix() + token, String.valueOf(userId), type.getExpire());
    }

    /**
     * 根据 token 获取登录用户 ID，不存在或已过期返回 null
     */
    public Long getLoginUserId(LoginTokenTypeEnum type, String token) {
        String value = redisUtils.get(type.getTokenPrefix() + token);
        if (value == null || value.isEmpty()) {
            return null;
        }
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * 删除登录 token
     */
    public void removeLoginToken(LoginTokenTypeEnum type, String token) {
        redisUtils.delete(type.getTokenPrefix() + token);
    }

    /**
     * 保存图片验证码
     */
    public void saveCaptcha(String captchaKey, String code) {
        redisUtils.set(CAPTCHA_PREFIX + captchaKey, code, CAPTCHA_EXPIRE);
    }

    /**
     * 获取图片验证码
     */
    public String getCaptcha(String captchaKey) {
        return redisUtils.get(CAPTCHA_PREFIX + captchaKey);
    }

    /**
     * 删除图片验证码（验证码一次性使用）
     */
    public void removeCaptcha(String captchaKey) {
        redisUtils.delete(CAPTCHA_PREFIX + captchaKey);
    }
}
