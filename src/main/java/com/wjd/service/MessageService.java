package com.wjd.service;

import com.wjd.common.Result;

import java.util.List;
import java.util.Map;

public interface MessageService {

    Result<Void> send(Long senderId, Long receiverId, String content, String contentType);

    Result<List<Map<String, Object>>> getConversations(Long userId);

    Result<List<Map<String, Object>>> getConversationMessages(Long userId, Long friendId);

    Result<Void> markConversationRead(Long userId, Long friendId);

    Result<Map<String, Object>> getUnreadCount(Long userId);

    Result<Void> deleteConversationRecords(Long userId, Long friendId);

    Result<Void> ackUnfriend(Long userId, Long otherUserId);

    Result<Void> sendTemp(Long senderId, Long receiverId, Long activityId, String content);

    Result<List<Map<String, Object>>> getTempMessages(Long userId, Long activityId, Long organizerId);

    Result<Void> deleteTempConversation(Long userId, Long activityId, Long organizerId);
}
