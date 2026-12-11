package com.smart.campus.web.task;

import com.smart.campus.utils.RedisUtils;
import com.smart.campus.web.biz.StudyRecordWebBiz;
import com.smart.campus.web.service.StudyRecordFlushService;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 学习上报定时落库任务
 * 从 Redis 队列分批取出上报消息批量落库，降低数据库写入频率。
 * 单轮最多消费若干批，消费失败时把本批消息回推队列等待下一轮重试。
 */
@Component
public class StudyReportFlushTask {

    private static final Logger log = LoggerFactory.getLogger(StudyReportFlushTask.class);

    /**
     * 单批消费条数
     */
    private static final int BATCH_SIZE = 200;

    /**
     * 单轮最多消费批次数（避免单次调度长时间占用）
     */
    private static final int MAX_ROUNDS = 5;

    @Resource
    private RedisUtils redisUtils;

    @Resource
    private StudyRecordFlushService studyRecordFlushService;

    @Scheduled(
            fixedDelayString = "${study.report.flush-interval-ms:10000}",
            initialDelayString = "${study.report.flush-initial-delay-ms:15000}")
    public void flush() {
        for (int round = 0; round < MAX_ROUNDS; round++) {
            List<String> rawItems = redisUtils.leftPop(StudyRecordWebBiz.REPORT_QUEUE_KEY, BATCH_SIZE);
            if (rawItems == null || rawItems.isEmpty()) {
                return;
            }
            try {
                studyRecordFlushService.flush(rawItems);
            } catch (Exception e) {
                log.error("学习上报批量落库失败，回推 {} 条待下次重试", rawItems.size(), e);
                requeue(rawItems);
                return;
            }
            if (rawItems.size() < BATCH_SIZE) {
                return;
            }
        }
    }

    private void requeue(List<String> rawItems) {
        for (String item : rawItems) {
            try {
                redisUtils.rightPush(StudyRecordWebBiz.REPORT_QUEUE_KEY, item);
            } catch (Exception e) {
                log.error("学习上报消息回推队列失败，已丢弃: {}", item, e);
            }
        }
    }
}
