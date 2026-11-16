package com.smart.campus.admin.component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.campus.admin.entity.bo.ResourceUploadSession;
import com.smart.campus.utils.RedisUtils;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;

/**
 * 资源分片上传 Redis 组件
 * 上传会话：smart-campus:resource:upload:{resourceId}
 * 处理任务队列：smart-campus:resource:process:queue
 */
@Component
public class ResourceUploadRedisComponent {

    private static final Logger logger = LoggerFactory.getLogger(ResourceUploadRedisComponent.class);

    private static final String SESSION_PREFIX = "smart-campus:resource:upload:";

    private static final String PROCESS_QUEUE = "smart-campus:resource:process:queue";

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private ObjectMapper objectMapper;

    @Value("${resource.upload-session-ttl-minutes:120}")
    private long sessionTtlMinutes;

    /**
     * 处理队列阻塞读取超时时间：超时未取到任务时返回 null，消费者线程继续下一轮阻塞
     */
    private static final Duration PROCESS_QUEUE_BLOCK_TIMEOUT = Duration.ofSeconds(5);

    /**
     * 保存上传会话
     */
    public void saveSession(ResourceUploadSession session) {
        try {
            String value = objectMapper.writeValueAsString(session);
            redisUtils.set(SESSION_PREFIX + session.getResourceId(), value, Duration.ofMinutes(sessionTtlMinutes));
        } catch (JsonProcessingException e) {
            logger.error("上传会话序列化失败：{}", session.getResourceId(), e);
            throw new IllegalStateException("上传会话序列化失败", e);
        }
    }

    /**
     * 获取上传会话，不存在或已过期返回 null
     */
    public ResourceUploadSession getSession(String resourceId) {
        String value = redisUtils.get(SESSION_PREFIX + resourceId);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return objectMapper.readValue(value, ResourceUploadSession.class);
        } catch (JsonProcessingException e) {
            logger.warn("上传会话解析失败：{}", resourceId, e);
            return null;
        }
    }

    /**
     * 移除上传会话
     */
    public void removeSession(String resourceId) {
        redisUtils.delete(SESSION_PREFIX + resourceId);
    }

    /**
     * 投递文件处理任务
     */
    public void pushProcessTask(String resourceId) {
        redisUtils.rightPush(PROCESS_QUEUE, resourceId);
    }

    /**
     * 阻塞地取出一个文件处理任务：队列为空时最多阻塞 5 秒，超时返回 null
     */
    public String takeProcessTask() {
        return redisUtils.leftPopBlocking(PROCESS_QUEUE, PROCESS_QUEUE_BLOCK_TIMEOUT);
    }
}
