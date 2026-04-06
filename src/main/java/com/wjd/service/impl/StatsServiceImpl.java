package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.Activity;
import com.wjd.mapper.*;
import com.wjd.service.RedisService;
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

    @Autowired
    private RedisService redisService;

    private static final String STATS_ADMIN_KEY = "stats:admin:dashboard";
    private static final String STATS_ORGANIZER_PREFIX = "stats:organizer:";
    private static final long STATS_CACHE_TTL = 60;

    @Override
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> adminDashboard() {
        Object cached = redisService.get(STATS_ADMIN_KEY);
        if (cached instanceof Map) {
            return Result.success((Map<String, Object>) cached);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("totalUsers", statsMapper.totalUsers());
        data.put("totalActivities", statsMapper.totalActivities());
        data.put("totalRegistrations", statsMapper.totalRegistrations());
        data.put("totalCheckins", statsMapper.totalCheckins());
        data.put("pendingAuditCount", statsMapper.pendingAuditCount());
        data.put("inProgressCount", statsMapper.inProgressCount());
        data.put("avgRating", Math.round(statsMapper.avgRating() * 10) / 10.0);
        data.put("organizerCount", statsMapper.organizerCount());

        // categoryStats: [{categoryName, count}]
        List<Map<String, Object>> catRaw = statsMapper.activityByCategory();
        List<Map<String, Object>> categoryStats = new java.util.ArrayList<>();
        for (Map<String, Object> m : catRaw) {
            Map<String, Object> item = new HashMap<>();
            item.put("categoryName", m.get("category"));
            item.put("count", m.get("cnt"));
            categoryStats.add(item);
        }
        data.put("categoryStats", categoryStats);

        // statusStats: [{status, count}]
        List<Map<String, Object>> statusRaw = statsMapper.activityCountByStatus();
        List<Map<String, Object>> statusStats = new java.util.ArrayList<>();
        for (Map<String, Object> m : statusRaw) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", m.get("status"));
            item.put("count", m.get("cnt"));
            statusStats.add(item);
        }
        data.put("statusStats", statusStats);

        data.put("recentActivities", statsMapper.recentActivities());
        data.put("topActivities", statsMapper.topActivities());
        data.put("userCountByRole", statsMapper.userCountByRole());
        data.put("newUsersThisMonth", statsMapper.newUsersThisMonth());
        data.put("newActivitiesThisMonth", statsMapper.newActivitiesThisMonth());
        data.put("activityTrend30d", statsMapper.activityTrend30d());
        data.put("registrationTrend30d", statsMapper.registrationTrend30d());
        data.put("userStatusDistribution", statsMapper.userStatusDistribution());
        redisService.set(STATS_ADMIN_KEY, data, STATS_CACHE_TTL);
        return Result.success(data);
    }

    @Override
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> organizerDashboard(Long creatorId) {
        String cacheKey = STATS_ORGANIZER_PREFIX + creatorId;
        Object cached = redisService.get(cacheKey);
        if (cached instanceof Map) {
            return Result.success((Map<String, Object>) cached);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("totalActivities", statsMapper.countByCreator(creatorId));
        data.put("totalParticipants", statsMapper.totalParticipantsByCreator(creatorId));
        data.put("totalRegistrations", statsMapper.totalRegistrationsByCreator(creatorId));
        data.put("totalCheckins", statsMapper.totalCheckinsByCreator(creatorId));
        data.put("avgRating", Math.round(statsMapper.avgRatingByCreator(creatorId) * 10) / 10.0);
        data.put("pendingReviewCount", statsMapper.totalPendingReviewByCreator(creatorId));

        // Status breakdown
        List<Map<String, Object>> statusRaw = statsMapper.activityStatusByCreator(creatorId);
        List<Map<String, Object>> statusStats = new java.util.ArrayList<>();
        for (Map<String, Object> m : statusRaw) {
            Map<String, Object> item = new HashMap<>();
            item.put("status", m.get("status"));
            item.put("count", m.get("cnt"));
            statusStats.add(item);
        }
        data.put("statusStats", statusStats);

        // Per-activity details
        data.put("activityList", statsMapper.activityStatsByCreator(creatorId));
        redisService.set(cacheKey, data, STATS_CACHE_TTL);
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
