package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.Notification;
import com.wjd.mapper.NotificationMapper;
import com.wjd.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class NotificationServiceImpl implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void send(Long userId, String title, String content, String type, Long relatedId) {
        Notification n = new Notification();
        n.setUserId(userId);
        n.setTitle(title);
        n.setContent(content);
        n.setType(type != null ? type : "SYSTEM");
        n.setRelatedId(relatedId);
        notificationMapper.insert(n);
    }

    @Override
    public Result<List<Notification>> listByUser(Long userId) {
        return Result.success(notificationMapper.findByUserId(userId));
    }

    @Override
    public Result<Map<String, Object>> getUnreadCount(Long userId) {
        int count = notificationMapper.countUnread(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", count);
        return Result.success(data);
    }

    @Override
    public Result<Void> markRead(Long id, Long userId) {
        notificationMapper.markRead(id, userId);
        return Result.success();
    }

    @Override
    public Result<Void> markAllRead(Long userId) {
        notificationMapper.markAllRead(userId);
        return Result.success();
    }

    @Override
    public Result<Void> deleteAllRead(Long userId) {
        notificationMapper.deleteAllRead(userId);
        return Result.success();
    }
}
