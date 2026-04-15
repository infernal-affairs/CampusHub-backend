package com.wjd.controller;

import com.wjd.annotation.RequireRole;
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
    @RequireRole("ORGANIZER")
    public Result<List<ActivityResponse>> myActivities() {
        Long creatorId = CurrentUserHolder.getUserId();
        return activityService.listByCreator(creatorId);
    }

    @GetMapping("/{id}")
    public Result<ActivityResponse> getDetail(@PathVariable Long id) {
        return activityService.getDetail(id);
    }

    @PostMapping
    @RequireRole("ORGANIZER")
    public Result<ActivityResponse> create(@RequestBody @Valid ActivityRequest request) {
        Long creatorId = CurrentUserHolder.getUserId();
        return activityService.create(request, creatorId);
    }

    @PutMapping("/{id}")
    @RequireRole("ORGANIZER")
    public Result<?> update(@PathVariable Long id, @RequestBody @Valid ActivityRequest request) {
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.organizerEdit(id, request, currentUserId);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ORGANIZER")
    public Result<Void> delete(@PathVariable Long id) {
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.delete(id, currentUserId);
    }

    @PutMapping("/{id}/submit")
    @RequireRole("ORGANIZER")
    public Result<Void> submit(@PathVariable Long id) {
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.submit(id, currentUserId);
    }

    @PutMapping("/{id}/withdraw")
    @RequireRole("ORGANIZER")
    public Result<Void> withdraw(@PathVariable Long id) {
        Long currentUserId = CurrentUserHolder.getUserId();
        return activityService.withdraw(id, currentUserId);
    }
}
