package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.ActivityResponse;
import com.wjd.dto.PageResponse;
import com.wjd.service.ActivityService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/activities")
public class AdminActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping
    public Result<java.util.List<ActivityResponse>> listAll() {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return activityService.listAllForAdmin();
    }

    @GetMapping("/pending")
    public Result<PageResponse<ActivityResponse>> listPending(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return activityService.listPendingAudit(pageNum, pageSize);
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return activityService.approve(id);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @RequestBody Map<String, String> body) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        String reason = body != null ? body.get("reason") : null;
        return activityService.reject(id, reason);
    }

    @PutMapping("/{id}/force-withdraw")
    public Result<Void> forceWithdraw(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return activityService.forceWithdraw(id);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return activityService.adminDelete(id);
    }
}
