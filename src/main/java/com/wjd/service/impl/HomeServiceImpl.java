package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.Activity;
import com.wjd.entity.Announcement;
import com.wjd.mapper.*;
import com.wjd.service.HomeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class HomeServiceImpl implements HomeService {

    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityRegistrationMapper registrationMapper;
    @Autowired
    private ActivityCheckinMapper checkinMapper;
    @Autowired
    private AnnouncementMapper announcementMapper;
    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public Result<Map<String, Object>> getHomeData(Long userId, List<String> roles) {
        Map<String, Object> data = new LinkedHashMap<>();

        // --- Featured activities (top 6 hot approved activities) ---
        List<Activity> allApproved = activityMapper.findApprovedWithPoster(6);
        List<Map<String, Object>> featured = new ArrayList<>();
        for (Activity a : allApproved) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("title", a.getTitle());
            m.put("description", a.getDescription());
            m.put("posterUrl", a.getPosterUrl());
            m.put("location", a.getLocation());
            m.put("startTime", a.getStartTime());
            m.put("currentParticipants", a.getCurrentParticipants());
            m.put("maxParticipants", a.getMaxParticipants());
            featured.add(m);
        }
        data.put("featured", featured);

        // --- Upcoming: user's next registered activity (not yet finished) ---
        List<Map<String, Object>> upcoming = activityMapper.findUpcomingByUser(userId, 3);
        data.put("upcoming", upcoming);

        // --- Latest announcement ---
        List<Announcement> activeAnnouncements = announcementMapper.findActive();
        if (!activeAnnouncements.isEmpty()) {
            Announcement latest = activeAnnouncements.get(0);
            Map<String, Object> ann = new LinkedHashMap<>();
            ann.put("id", latest.getId());
            ann.put("title", latest.getTitle());
            ann.put("content", latest.getContent());
            ann.put("type", latest.getType());
            ann.put("createdAt", latest.getCreatedAt());
            data.put("latestAnnouncement", ann);
        }

        // --- Personal stats ---
        Map<String, Object> stats = new LinkedHashMap<>();
        int registered = registrationMapper.countRegisteredByUser(userId);
        int checkedIn = checkinMapper.countByUser(userId);
        stats.put("registeredCount", registered);
        stats.put("checkinCount", checkedIn);

        // Role-specific stats
        if (roles != null && roles.contains("ORGANIZER")) {
            int created = activityMapper.countByCreator(userId);
            int pendingReview = registrationMapper.countPendingByCreator(userId);
            stats.put("createdCount", created);
            stats.put("pendingReviewCount", pendingReview);
        }
        if (roles != null && roles.contains("ADMIN")) {
            int pendingAudit = activityMapper.countPendingAudit();
            int totalUsers = activityMapper.countTotalUsers();
            stats.put("pendingAuditCount", pendingAudit);
            stats.put("totalUsers", totalUsers);
        }

        int unreadNotif = notificationMapper.countUnread(userId);
        stats.put("unreadNotifications", unreadNotif);
        data.put("stats", stats);

        return Result.success(data);
    }
}
