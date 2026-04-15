package com.wjd.controller;

import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.service.StatsService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping("/admin/dashboard")
    @RequireRole("ADMIN")
    public Result<Map<String, Object>> adminDashboard() {
        return statsService.adminDashboard();
    }

    @GetMapping("/organizer/dashboard")
    @RequireRole("ORGANIZER")
    public Result<Map<String, Object>> organizerDashboard() {
        Long creatorId = CurrentUserHolder.getUserId();
        return statsService.organizerDashboard(creatorId);
    }

    @GetMapping("/activity/{activityId}")
    public Result<Map<String, Object>> activityStats(@PathVariable Long activityId) {
        return statsService.activityStats(activityId);
    }
}
