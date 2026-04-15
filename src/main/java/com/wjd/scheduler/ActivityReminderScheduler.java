package com.wjd.scheduler;

import com.wjd.entity.Activity;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityRegistrationMapper;
import com.wjd.service.NotificationService;
import com.wjd.service.RedisService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 活动即将开始定时提醒：
 * 每 5 分钟扫描一次，对 30 分钟内即将开始的活动，
 * 向所有已报名用户发送通知，每个活动仅提醒一次。
 */
@Component
public class ActivityReminderScheduler {

    private static final Logger log = LoggerFactory.getLogger(ActivityReminderScheduler.class);

    private static final String REMINDER_KEY_PREFIX = "activity:reminded:";
    private static final int REMIND_BEFORE_MINUTES = 30;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM-dd HH:mm");

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisService redisService;

    @Scheduled(fixedRate = 300000) // 5 minutes
    public void remindUpcomingActivities() {
        List<Activity> soonActivities = activityMapper.findStartingSoon(REMIND_BEFORE_MINUTES);
        int reminded = 0;

        for (Activity activity : soonActivities) {
            String key = REMINDER_KEY_PREFIX + activity.getId();
            // 已经提醒过则跳过
            if (redisService.get(key) != null) {
                continue;
            }

            // 查询已报名用户
            List<Long> userIds = registrationMapper.findRegisteredUserIds(activity.getId());
            if (userIds.isEmpty()) {
                continue;
            }

            // 计算距开始的分钟数
            long minutesLeft = Duration.between(LocalDateTime.now(), activity.getStartTime()).toMinutes();
            String startStr = activity.getStartTime().format(FMT);

            String title = "活动即将开始提醒";
            String content = String.format("您报名的活动「%s」将于 %s（约%d分钟后）在 %s 开始，请提前做好准备。",
                    activity.getTitle(), startStr, Math.max(minutesLeft, 1), activity.getLocation());

            for (Long userId : userIds) {
                notificationService.send(userId, title, content, "ACTIVITY_REMINDER", activity.getId());
            }

            // 标记已提醒，TTL 设为活动开始时间之后 1 小时，防止重复提醒
            long ttlSeconds = Duration.between(LocalDateTime.now(), activity.getStartTime()).getSeconds() + 3600;
            redisService.set(key, "1", Math.max(ttlSeconds, 60));

            reminded++;
            log.info("活动提醒已发送: activityId={}, title={}, 通知人数={}", activity.getId(), activity.getTitle(), userIds.size());
        }

        if (reminded > 0) {
            log.info("本轮活动提醒完成: 提醒活动数={}", reminded);
        }
    }
}
