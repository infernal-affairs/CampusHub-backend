package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.AnnouncementRequest;
import com.wjd.entity.Announcement;
import com.wjd.service.AnnouncementService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private com.wjd.mapper.AnnouncementReadMapper announcementReadMapper;

    @GetMapping
    public Result<List<Announcement>> listActive() {
        return announcementService.listActive();
    }

    @GetMapping("/all")
    public Result<List<Announcement>> listAll() {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return announcementService.listAll();
    }

    @PostMapping
    public Result<Announcement> create(@RequestBody @Valid AnnouncementRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        Long creatorId = CurrentUserHolder.getUserId();
        return announcementService.create(request, creatorId);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid AnnouncementRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return announcementService.update(id, request);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return announcementService.updateStatus(id, status);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return announcementService.delete(id);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount() {
        Long userId = CurrentUserHolder.getUserId();
        int count = announcementReadMapper.countUnreadByUser(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", count);
        return Result.success(data);
    }

    @GetMapping("/read-ids")
    public Result<List<Long>> readIds() {
        Long userId = CurrentUserHolder.getUserId();
        return Result.success(announcementReadMapper.findReadIdsByUser(userId));
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        Long userId = CurrentUserHolder.getUserId();
        announcementReadMapper.markRead(userId, id);
        return Result.success();
    }

    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        Long userId = CurrentUserHolder.getUserId();
        announcementReadMapper.markAllRead(userId);
        return Result.success();
    }
}
