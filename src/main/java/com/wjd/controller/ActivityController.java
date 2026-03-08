package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.service.ActivityService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/activities")
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @GetMapping
    public Result<PageResponse<ActivityResponse>> listPublic(ActivityQuery query) {
        return activityService.listPublic(query);
    }

    @GetMapping("/my")
    public Result<List<ActivityResponse>> myActivities() {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可查看");
        }
        Long creatorId = CurrentUserHolder.getUserId();
        return activityService.listByCreator(creatorId);
    }

    @GetMapping("/{id}")
    public Result<ActivityResponse> getDetail(@PathVariable Long id) {
        return activityService.getDetail(id);
    }

    @PostMapping
    public Result<ActivityResponse> create(@RequestBody @Valid ActivityRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可创建活动");
        }
        Long creatorId = CurrentUserHolder.getUserId();
        return activityService.create(request, creatorId);
    }

    @PutMapping("/{id}")
    public Result<ActivityResponse> update(@PathVariable Long id, @RequestBody @Valid ActivityRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可编辑活动");
        }
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.update(id, request, currentUserId);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可删除活动");
        }
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.delete(id, currentUserId);
    }

    @PutMapping("/{id}/submit")
    public Result<Void> submit(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可提交审核");
        }
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.submit(id, currentUserId);
    }

    @PutMapping("/{id}/withdraw")
    public Result<Void> withdraw(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可下架活动");
        }
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.withdraw(id, currentUserId);
    }
}
