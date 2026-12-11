package com.smart.campus.utils;

import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * Redis 基础操作工具
 * 统一使用 StringRedisTemplate，值以字符串存储；业务语义封装在 RedisComponent。
 */
@Component
public class RedisUtils {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 写入字符串（永久有效）
     */
    public void set(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    /**
     * 写入字符串并设置过期时间
     */
    public void set(String key, String value, Duration timeout) {
        stringRedisTemplate.opsForValue().set(key, value, timeout);
    }

    /**
     * 读取字符串
     */
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 删除 key
     */
    public Boolean delete(String key) {
        return stringRedisTemplate.delete(key);
    }

    /**
     * 判断 key 是否存在
     */
    public Boolean hasKey(String key) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }

    /**
     * 设置 key 过期时间
     */
    public Boolean expire(String key, Duration timeout) {
        return stringRedisTemplate.expire(key, timeout);
    }

    /**
     * 获取 key 剩余有效期（秒），-1 永久，-2 不存在
     */
    public Long getExpire(String key) {
        return stringRedisTemplate.getExpire(key);
    }

    /**
     * 自增
     */
    public Long increment(String key, long delta) {
        return stringRedisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 自减
     */
    public Long decrement(String key, long delta) {
        return stringRedisTemplate.opsForValue().decrement(key, delta);
    }

    /**
     * key 不存在时写入并设置过期时间，返回是否写入成功
     */
    public Boolean setIfAbsent(String key, String value, Duration timeout) {
        return stringRedisTemplate.opsForValue().setIfAbsent(key, value, timeout);
    }

    /**
     * 从列表尾部写入元素
     */
    public Long rightPush(String key, String value) {
        return stringRedisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * 从列表头部取出元素（队列语义）
     */
    public String leftPop(String key) {
        return stringRedisTemplate.opsForList().leftPop(key);
    }

    /**
     * 从列表头部批量取出元素（LPOP key count 语义），队列为空返回空集合
     */
    public List<String> leftPop(String key, long count) {
        return stringRedisTemplate.opsForList().leftPop(key, count);
    }

    /**
     * 阻塞地从列表头部取出元素（BLPOP 语义），队列为空时最多阻塞 timeout，超时返回 null
     */
    public String leftPopBlocking(String key, Duration timeout) {
        return stringRedisTemplate.opsForList().leftPop(key, timeout);
    }
}
