package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.FeedbackRequest;
import com.wjd.entity.Activity;
import com.wjd.entity.ActivityFeedback;
import com.wjd.entity.ActivityRegistration;
import com.wjd.mapper.ActivityFeedbackMapper;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityRegistrationMapper;
import com.wjd.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Autowired
    private ActivityFeedbackMapper feedbackMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Override
    public Result<ActivityFeedback> submit(Long activityId, Long userId, FeedbackRequest request) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }

        // 只有报名过的用户才能评价
        ActivityRegistration reg = registrationMapper.findByActivityAndUser(activityId, userId);
        if (reg == null) {
            return Result.error("您未报名该活动，无法评价");
        }

        // 不能重复评价
        ActivityFeedback existing = feedbackMapper.findByActivityAndUser(activityId, userId);
        if (existing != null) {
            return Result.error("您已评价过该活动");
        }

        ActivityFeedback fb = new ActivityFeedback();
        fb.setActivityId(activityId);
        fb.setUserId(userId);
        fb.setRating(request.getRating());
        fb.setComment(request.getComment());
        feedbackMapper.insert(fb);
        return Result.success(fb);
    }

    @Override
    public Result<List<ActivityFeedback>> listByActivity(Long activityId) {
        return Result.success(feedbackMapper.findByActivityId(activityId));
    }

    @Override
    public Result<Map<String, Object>> getStats(Long activityId) {
        Double avg = feedbackMapper.getAvgRating(activityId);
        List<ActivityFeedback> list = feedbackMapper.findByActivityId(activityId);
        Map<String, Object> stats = new HashMap<>();
        stats.put("avgRating", avg != null ? Math.round(avg * 10) / 10.0 : 0);
        stats.put("totalCount", list.size());
        return Result.success(stats);
    }
}
