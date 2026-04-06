package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.entity.Notification;
import com.wjd.service.NotificationService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping
    public Result<List<Notification>> list() {
        Long userId = CurrentUserHolder.getUserId();
        return notificationService.listByUser(userId);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount() {
        Long userId = CurrentUserHolder.getUserId();
        return notificationService.getUnreadCount(userId);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markRead(@PathVariable Long id) {
        Long userId = CurrentUserHolder.getUserId();
        return notificationService.markRead(id, userId);
    }

    @PutMapping("/read-all")
    public Result<Void> markAllRead() {
        Long userId = CurrentUserHolder.getUserId();
        return notificationService.markAllRead(userId);
    }

    @DeleteMapping("/read")
    public Result<Void> deleteAllRead() {
        Long userId = CurrentUserHolder.getUserId();
        return notificationService.deleteAllRead(userId);
    }
}
