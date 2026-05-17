package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.ActivitySummaryRequest;
import com.wjd.entity.Activity;
import com.wjd.entity.ActivitySummary;
import com.wjd.entity.UserAccount;
import com.wjd.mapper.ActivityCheckinMapper;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivitySummaryMapper;
import com.wjd.mapper.UserAccountMapper;
import com.wjd.service.ActivitySummaryService;
import com.wjd.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivitySummaryServiceImpl implements ActivitySummaryService {

    @Autowired
    private ActivitySummaryMapper summaryMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityCheckinMapper checkinMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private NotificationService notificationService;

    @Override
    @Transactional
    public Result<ActivitySummary> submit(Long activityId, Long creatorId, ActivitySummaryRequest request) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(creatorId)) {
            return Result.error("只能为自己创建的活动撰写总结");
        }
        if (!"FINISHED".equals(activity.getStatus())) {
            return Result.error("只有已结束的活动才能撰写总结");
        }

        // 查看是否已有总结（更新 or 新增）
        ActivitySummary existing = summaryMapper.findByActivityId(activityId);
        boolean isUpdate = existing != null;

        ActivitySummary summary;
        if (isUpdate) {
            existing.setContent(request.getContent());
            existing.setImages(request.getImages());
            summaryMapper.update(existing);
            summary = existing;
        } else {
            summary = new ActivitySummary();
            summary.setActivityId(activityId);
            summary.setCreatorId(creatorId);
            summary.setContent(request.getContent());
            summary.setImages(request.getImages());
            summaryMapper.insert(summary);
        }

        // 通知所有已签到的用户
        if (!isUpdate) {
            UserAccount creator = userAccountMapper.findById(creatorId);
            String creatorName = creator != null && creator.getNickname() != null
                    ? creator.getNickname() : "组织者";
            List<Long> checkedInUserIds = checkinMapper.findCheckedInUserIds(activityId);
            for (Long uid : checkedInUserIds) {
                notificationService.send(uid,
                        "活动总结发布",
                        "您参加的活动【" + activity.getTitle() + "】，组织者" + creatorName + "已发布活动总结，请前往活动详情页查看。",
                        "ACTIVITY_SUMMARY", activityId);
            }
        }

        return Result.success(summary);
    }

    @Override
    public Result<ActivitySummary> getByActivity(Long activityId) {
        ActivitySummary summary = summaryMapper.findByActivityId(activityId);
        if (summary == null) {
            return Result.error("该活动暂无总结");
        }
        return Result.success(summary);
    }
}
