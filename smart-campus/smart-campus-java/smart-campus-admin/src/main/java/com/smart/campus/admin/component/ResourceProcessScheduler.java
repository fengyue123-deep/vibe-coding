package com.smart.campus.admin.component;

import com.smart.campus.admin.biz.ResourceUploadAdminBiz;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * 资源处理任务消费者
 * 轮询 Redis 队列，将文件处理任务交给固定线程池异步执行，限制并发处理数量。
 */
@Component
public class ResourceProcessScheduler {

    private static final Logger logger = LoggerFactory.getLogger(ResourceProcessScheduler.class);

    /**
     * 并发处理线程数
     */
    private static final int WORKER_COUNT = 2;

    @Resource
    private ResourceUploadRedisComponent resourceUploadRedis;

    @Resource
    private ResourceUploadAdminBiz resourceUploadAdminBiz;

    private final ExecutorService executor = Executors.newFixedThreadPool(WORKER_COUNT);

    private final Semaphore slots = new Semaphore(WORKER_COUNT);

    @Scheduled(fixedDelay = 1000)
    public void poll() {
        while (slots.tryAcquire()) {
            String resourceId;
            try {
                resourceId = resourceUploadRedis.popProcessTask();
            } catch (Exception e) {
                slots.release();
                logger.error("资源处理队列读取失败", e);
                return;
            }
            if (!StringUtils.hasText(resourceId)) {
                slots.release();
                return;
            }
            executor.submit(() -> {
                try {
                    resourceUploadAdminBiz.processTask(resourceId);
                } catch (Exception e) {
                    logger.error("资源异步处理异常：{}", resourceId, e);
                } finally {
                    slots.release();
                }
            });
        }
    }

    @PreDestroy
    public void shutdown() {
        executor.shutdown();
    }
}
