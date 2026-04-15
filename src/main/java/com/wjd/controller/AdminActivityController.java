package com.wjd.controller;

import com.wjd.annotation.OpLog;
import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.dto.ActivityResponse;
import com.wjd.dto.PageResponse;
import com.wjd.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/activities")
public class AdminActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping
    @RequireRole("ADMIN")
    public Result<java.util.List<ActivityResponse>> listAll() {
        return activityService.listAllForAdmin();
    }

    @GetMapping("/pending")
    @RequireRole("ADMIN")
    public Result<PageResponse<ActivityResponse>> listPending(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return activityService.listPendingAudit(pageNum, pageSize);
    }

    @OpLog(type = "APPROVE_ACTIVITY", targetType = "ACTIVITY")
    @PutMapping("/{id}/approve")
    @RequireRole("ADMIN")
    public Result<Void> approve(@PathVariable Long id) {
        return activityService.approve(id);
    }

    @OpLog(type = "REJECT_ACTIVITY", targetType = "ACTIVITY")
    @PutMapping("/{id}/reject")
    @RequireRole("ADMIN")
    public Result<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String reason = body != null ? body.get("reason") : null;
        return activityService.reject(id, reason);
    }

    @OpLog(type = "FORCE_WITHDRAW_ACTIVITY", targetType = "ACTIVITY")
    @PutMapping("/{id}/force-withdraw")
    @RequireRole("ADMIN")
    public Result<Void> forceWithdraw(@PathVariable Long id) {
        return activityService.forceWithdraw(id);
    }

    @OpLog(type = "DELETE_ACTIVITY", targetType = "ACTIVITY")
    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        return activityService.adminDelete(id);
    }
}
