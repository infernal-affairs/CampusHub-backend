package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.service.StatsService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/admin/dashboard")
    public Result<Map<String, Object>> adminDashboard() {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return statsService.adminDashboard();
    }

    @GetMapping("/organizer/dashboard")
    public Result<Map<String, Object>> organizerDashboard() {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "无权限访问");
        }
        Long creatorId = CurrentUserHolder.getUserId();
        return statsService.organizerDashboard(creatorId);
    }

    @GetMapping("/activity/{activityId}")
    public Result<Map<String, Object>> activityStats(@PathVariable Long activityId) {
        return statsService.activityStats(activityId);
    }
}
