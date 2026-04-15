package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.SendMessageRequest;
import com.wjd.service.MessageService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping
    public Result<Void> send(@RequestBody @Valid SendMessageRequest request) {
        Long senderId = CurrentUserHolder.getUserId();
        return messageService.send(senderId, request.getReceiverId(), request.getContent(), request.getContentType());
    }

    @GetMapping("/conversations")
    public Result<List<Map<String, Object>>> getConversations() {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.getConversations(userId);
    }

    @GetMapping("/conversations/{friendId}")
    public Result<List<Map<String, Object>>> getConversationMessages(@PathVariable Long friendId) {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.getConversationMessages(userId, friendId);
    }

    @PutMapping("/conversations/{friendId}/read")
    public Result<Void> markRead(@PathVariable Long friendId) {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.markConversationRead(userId, friendId);
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount() {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.getUnreadCount(userId);
    }

    @DeleteMapping("/conversations/{friendId}/records")
    public Result<Void> deleteRecords(@PathVariable Long friendId) {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.deleteConversationRecords(userId, friendId);
    }

    @DeleteMapping("/conversations/{otherUserId}/unfriend-ack")
    public Result<Void> ackUnfriend(@PathVariable Long otherUserId) {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.ackUnfriend(userId, otherUserId);
    }

    // === 临时对话 ===

    @PostMapping("/temp")
    public Result<Void> sendTemp(@RequestBody Map<String, Object> body) {
        Long senderId = CurrentUserHolder.getUserId();
        Long receiverId = Long.valueOf(body.get("receiverId").toString());
        Long activityId = Long.valueOf(body.get("activityId").toString());
        String content = body.get("content").toString();
        return messageService.sendTemp(senderId, receiverId, activityId, content);
    }

    @GetMapping("/temp/{activityId}/{organizerId}")
    public Result<List<Map<String, Object>>> getTempMessages(@PathVariable Long activityId, @PathVariable Long organizerId) {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.getTempMessages(userId, activityId, organizerId);
    }

    @DeleteMapping("/temp/{activityId}/{organizerId}")
    public Result<Void> deleteTempConversation(@PathVariable Long activityId, @PathVariable Long organizerId) {
        Long userId = CurrentUserHolder.getUserId();
        return messageService.deleteTempConversation(userId, activityId, organizerId);
    }
}
