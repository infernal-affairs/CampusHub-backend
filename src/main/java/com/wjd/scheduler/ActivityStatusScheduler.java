package com.wjd.scheduler;

import com.wjd.mapper.ActivityMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ActivityStatusScheduler {

    private static final Logger log = LoggerFactory.getLogger(ActivityStatusScheduler.class);

    @Autowired
    private ActivityMapper activityMapper;

    /**
     * 每分钟执行一次活动状态自动流转：
     * 1. APPROVED → REGISTRATION_CLOSED（报名截止时间已过）
     * 2. APPROVED/REGISTRATION_CLOSED → IN_PROGRESS（活动开始时间已过）
     * 3. IN_PROGRESS → FINISHED（活动结束时间已过）
     */
    @Scheduled(fixedRate = 60000)
    public void autoTransitionStatus() {
        int closed = activityMapper.closeExpiredRegistrations();
        int started = activityMapper.startBegunActivities();
        int finished = activityMapper.finishEndedActivities();

        if (closed > 0 || started > 0 || finished > 0) {
            log.info("活动状态自动流转: 关闭报名={}, 开始进行={}, 已结束={}", closed, started, finished);
        }
    }
}
