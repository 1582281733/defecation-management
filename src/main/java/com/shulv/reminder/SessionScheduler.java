package com.shulv.reminder;

import com.shulv.record.RecordService;
import com.shulv.workflow.BowelWorkflow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SessionScheduler {

    private static final Logger log = LoggerFactory.getLogger(SessionScheduler.class);

    private final RecordService recordService;
    private final BowelWorkflow workflow;

    public SessionScheduler(RecordService recordService, BowelWorkflow workflow) {
        this.recordService = recordService;
        this.workflow = workflow;
    }

    @Scheduled(initialDelay = 5000, fixedDelay = 15000)
    public void tick() {
        List<Long> userIds = recordService.findOngoingUserIds();
        for (Long userId : userIds) {
            closeOne(userId);
        }
    }

    private void closeOne(long userId) {
        try {
            workflow.closeAndReconcile(userId);
        } catch (RuntimeException ex) {
            log.warn("自动结束排便记录失败 userId={}", userId, ex);
        }
    }
}
