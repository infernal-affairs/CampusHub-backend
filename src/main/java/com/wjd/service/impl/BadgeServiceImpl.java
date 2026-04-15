package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityRegistrationMapper;
import com.wjd.mapper.FriendRequestMapper;
import com.wjd.mapper.MessageMapper;
import com.wjd.service.BadgeService;
import com.wjd.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BadgeServiceImpl implements BadgeService {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private MessageMapper messageMapper;

    @Autowired
    private FriendRequestMapper friendRequestMapper;

    @Autowired
    private RedisService redisService;

    private static final String BADGE_CACHE_PREFIX = "badge:";
    private static final long BADGE_CACHE_TTL = 10; // seconds

    @Override
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> getBadges(Long userId, List<String> roles) {
        String cacheKey = BADGE_CACHE_PREFIX + userId;
        Object cached = redisService.get(cacheKey);
        if (cached instanceof Map) {
            return Result.success((Map<String, Object>) cached);
        }

        Map<String, Object> badges = new HashMap<>();

        // Admin: pending audit count
        if (roles != null && roles.contains("ADMIN")) {
            int pendingAudit = activityMapper.findPendingAudit().size();
            badges.put("pendingAudit", pendingAudit > 0);
        }

        // Organizer: has pending registrations to review
        if (roles != null && roles.contains("ORGANIZER")) {
            int pendingRegs = registrationMapper.countPendingByCreator(userId);
            badges.put("pendingRegistrations", pendingRegs > 0);
            badges.put("pendingByActivity", registrationMapper.countPendingGroupByActivity(userId));
        }

        // All non-admin: unread message count + pending friend requests
        if (roles == null || !roles.contains("ADMIN")) {
            int unreadMsg = messageMapper.countUnread(userId);
            badges.put("unreadMessages", unreadMsg);
            int pendingFriendReqs = friendRequestMapper.countPending(userId);
            badges.put("pendingFriendRequests", pendingFriendReqs);
        }

        redisService.set(cacheKey, badges, BADGE_CACHE_TTL);
        return Result.success(badges);
    }
}
