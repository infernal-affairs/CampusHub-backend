package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityRegistrationMapper;
import com.wjd.service.RedisService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/badges")
public class BadgeController {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private RedisService redisService;

    private static final String BADGE_CACHE_PREFIX = "badge:";
    private static final long BADGE_CACHE_TTL = 10; // seconds

    @GetMapping
    @SuppressWarnings("unchecked")
    public Result<Map<String, Object>> getBadges() {
        Long userId = CurrentUserHolder.getUserId();
        List<String> roles = CurrentUserHolder.getRoles();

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

        redisService.set(cacheKey, badges, BADGE_CACHE_TTL);
        return Result.success(badges);
    }
}
