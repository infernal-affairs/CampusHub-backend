package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.Activity;
import com.wjd.mapper.*;
import com.wjd.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private StatsMapper statsMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private ActivityCheckinMapper checkinMapper;

    @Autowired
    private ActivityFeedbackMapper feedbackMapper;

    @Override
    public Result<Map<String, Object>> adminDashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", statsMapper.totalUsers());
        data.put("userCountByRole", statsMapper.userCountByRole());
        data.put("totalActivities", statsMapper.totalActivities());
        data.put("activityCountByStatus", statsMapper.activityCountByStatus());
        data.put("newUsersThisMonth", statsMapper.newUsersThisMonth());
        data.put("newActivitiesThisMonth", statsMapper.newActivitiesThisMonth());
        data.put("activityTrend30d", statsMapper.activityTrend30d());
        data.put("registrationTrend30d", statsMapper.registrationTrend30d());
        data.put("activityByCategory", statsMapper.activityByCategory());
        data.put("topActivities", statsMapper.topActivities());
        data.put("userStatusDistribution", statsMapper.userStatusDistribution());
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> organizerDashboard(Long creatorId) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalActivities", statsMapper.countByCreator(creatorId));
        data.put("totalParticipants", statsMapper.totalParticipantsByCreator(creatorId));
        data.put("activityList", statsMapper.activityStatsByCreator(creatorId));
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> activityStats(Long activityId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        Map<String, Object> data = new HashMap<>();
        int regCount = registrationMapper.countByActivityId(activityId);
        int checkinCount = checkinMapper.countByActivityId(activityId);
        Double avgRating = feedbackMapper.getAvgRating(activityId);

        data.put("activityId", activityId);
        data.put("title", activity.getTitle());
        data.put("maxParticipants", activity.getMaxParticipants());
        data.put("registrationCount", regCount);
        data.put("checkinCount", checkinCount);
        data.put("registrationRate", activity.getMaxParticipants() > 0
                ? Math.round((double) regCount / activity.getMaxParticipants() * 1000) / 10.0 : 0);
        data.put("checkinRate", regCount > 0
                ? Math.round((double) checkinCount / regCount * 1000) / 10.0 : 0);
        data.put("avgRating", avgRating != null ? Math.round(avgRating * 10) / 10.0 : 0);
        return Result.success(data);
    }
}
