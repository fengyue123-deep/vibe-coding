package com.smart.campus.admin.component;

import com.smart.campus.admin.biz.ResourceUploadAdminBiz;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 资源处理任务消费者
 * 使用 BLPOP 阻塞读取 Redis 队列（不再定时轮询），固定工作线程数限制并发处理数量。
 */
@Component
public class ResourceProcessConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ResourceProcessConsumer.class);

    /**
     * 并发处理线程数
     */
    private static final int WORKER_COUNT = 2;

    /**
     * 队列读取异常后的重试间隔（毫秒）
     */
    private static final long ERROR_RETRY_MILLIS = 1000L;

    /**
     * 停机等待工作线程结束的秒数
     */
    private static final long SHUTDOWN_WAIT_SECONDS = 5L;

    @Resource
    private ResourceUploadRedisComponent resourceUploadRedis;

    @Resource
    private ResourceUploadAdminBiz resourceUploadAdminBiz;

    private final ExecutorService executor = Executors.newFixedThreadPool(WORKER_COUNT, new WorkerThreadFactory());

    private volatile boolean running = true;

    @PostConstruct
    public void start() {
        for (int i = 0; i < WORKER_COUNT; i++) {
            executor.submit(this::consumeLoop);
        }
        logger.info("资源处理队列消费者已启动，工作线程数：{}", WORKER_COUNT);
    }

    /**
     * 阻塞读取并处理任务：无任务时最多阻塞 5 秒，超时后继续下一轮
     */
    private void consumeLoop() {
        while (running && !Thread.currentThread().isInterrupted()) {
            String resourceId;
            try {
                resourceId = resourceUploadRedis.takeProcessTask();
            } catch (Exception e) {
                if (!running || Thread.currentThread().isInterrupted()) {
                    break;
                }
                logger.error("资源处理队列阻塞读取失败，{} 毫秒后重试", ERROR_RETRY_MILLIS, e);
                sleepQuietly(ERROR_RETRY_MILLIS);
                continue;
            }
            if (!StringUtils.hasText(resourceId)) {
                continue;
            }
            try {
                resourceUploadAdminBiz.processTask(resourceId);
            } catch (Exception e) {
                logger.error("资源异步处理异常：{}", resourceId, e);
            }
        }
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        executor.shutdownNow();
        try {
            if (!executor.awaitTermination(SHUTDOWN_WAIT_SECONDS, TimeUnit.SECONDS)) {
                logger.warn("资源处理队列消费者未在 {} 秒内停止", SHUTDOWN_WAIT_SECONDS);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        logger.info("资源处理队列消费者已停止");
    }

    private static final class WorkerThreadFactory implements ThreadFactory {

        private final AtomicInteger index = new AtomicInteger(1);

        @Override
        public Thread newThread(Runnable runnable) {
            Thread thread = new Thread(runnable, "resource-process-worker-" + index.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        }
    }
}
