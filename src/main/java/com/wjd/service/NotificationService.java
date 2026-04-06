package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.entity.Notification;

import java.util.List;
import java.util.Map;

public interface NotificationService {

    void send(Long userId, String title, String content, String type, Long relatedId);

    Result<List<Notification>> listByUser(Long userId);

    Result<Map<String, Object>> getUnreadCount(Long userId);

    Result<Void> markRead(Long id, Long userId);

    Result<Void> markAllRead(Long userId);

    Result<Void> deleteAllRead(Long userId);
}
