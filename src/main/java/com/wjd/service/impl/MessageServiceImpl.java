package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.Message;
import com.wjd.entity.UserAccount;
import com.wjd.mapper.*;
import com.wjd.service.MessageService;
import com.wjd.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class MessageServiceImpl implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Autowired
    private UserAccountMapper userAccountMapper;
    @Autowired
    private FriendshipMapper friendshipMapper;
    @Autowired
    private ActivityRegistrationMapper registrationMapper;
    @Autowired
    private RedisService redisService;

    private static final String MSG_UNREAD_PREFIX = "msg:unread:";

    @Override
    public Result<Void> send(Long senderId, Long receiverId, String content, String contentType) {
        if (senderId.equals(receiverId)) return Result.error("不能给自己发送私信");

        UserAccount receiver = userAccountMapper.findById(receiverId);
        if (receiver == null) return Result.error("目标用户不存在");

        if (!friendshipMapper.areFriends(senderId, receiverId)) {
            return Result.error("请先添加对方为好友");
        }

        Message msg = new Message();
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setContent(content);
        msg.setContentType(contentType != null ? contentType : "TEXT");
        msg.setConversationType("FRIEND");
        messageMapper.insert(msg);

        redisService.delete(MSG_UNREAD_PREFIX + receiverId);
        redisService.delete("badge:" + receiverId);
        return Result.success();
    }

    @Override
    public Result<List<Map<String, Object>>> getConversations(Long userId) {
        List<Map<String, Object>> conversations = messageMapper.findConversations(userId);
        for (Map<String, Object> conv : conversations) {
            Long otherUserId = ((Number) conv.get("otherUserId")).longValue();
            UserAccount other = userAccountMapper.findById(otherUserId);
            if (other != null) {
                conv.put("otherNickname", other.getNickname() != null ? other.getNickname() : other.getUsername());
                conv.put("otherAvatar", other.getAvatar());
            }
            // 检查好友备注
            var fs = friendshipMapper.findByUserAndFriend(userId, otherUserId);
            if (fs != null && fs.getRemark() != null && !fs.getRemark().isEmpty()) {
                conv.put("otherRemark", fs.getRemark());
            }
        }
        return Result.success(conversations);
    }

    @Override
    public Result<List<Map<String, Object>>> getConversationMessages(Long userId, Long friendId) {
        List<Message> messages = messageMapper.findFriendConversation(userId, friendId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Message m : messages) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", m.getId());
            item.put("senderId", m.getSenderId());
            item.put("receiverId", m.getReceiverId());
            item.put("content", m.getContent());
            item.put("contentType", m.getContentType());
            item.put("isRead", m.getIsRead());
            item.put("createdAt", m.getCreatedAt());
            item.put("isMine", m.getSenderId().equals(userId));
            result.add(item);
        }
        return Result.success(result);
    }

    @Override
    public Result<Void> markConversationRead(Long userId, Long friendId) {
        messageMapper.markConversationRead(userId, friendId);
        redisService.delete(MSG_UNREAD_PREFIX + userId);
        redisService.delete("badge:" + userId);
        return Result.success();
    }

    @Override
    public Result<Map<String, Object>> getUnreadCount(Long userId) {
        String cacheKey = MSG_UNREAD_PREFIX + userId;
        Object cached = redisService.get(cacheKey);
        int count;
        if (cached instanceof Number) {
            count = ((Number) cached).intValue();
        } else {
            count = messageMapper.countUnread(userId);
            redisService.set(cacheKey, count, 30);
        }
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", count);
        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> deleteConversationRecords(Long userId, Long friendId) {
        // 逻辑删除当前用户的消息
        messageMapper.logicalDeleteBySender(userId, friendId);
        messageMapper.logicalDeleteByReceiver(userId, friendId);
        // 物理删除双方都标记删除的消息
        messageMapper.physicalDeleteBothDeleted(userId, friendId);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> ackUnfriend(Long userId, Long otherUserId) {
        // 物理删除两人所有聊天记录
        messageMapper.physicalDeleteAll(userId, otherUserId);
        redisService.delete(MSG_UNREAD_PREFIX + userId);
        redisService.delete("badge:" + userId);
        return Result.success();
    }

    // === 临时对话 ===

    @Override
    public Result<Void> sendTemp(Long senderId, Long receiverId, Long activityId, String content) {
        if (senderId.equals(receiverId)) return Result.error("不能给自己发送消息");

        // 验证活动报名关系
        boolean hasRelation = registrationMapper.existsByUserAndCreator(senderId, receiverId)
                || registrationMapper.existsByUserAndCreator(receiverId, senderId);
        if (!hasRelation) return Result.error("仅限有活动报名关系的学生与组织者使用临时对话");

        Message msg = new Message();
        msg.setSenderId(senderId);
        msg.setReceiverId(receiverId);
        msg.setContent(content);
        msg.setContentType("TEXT");
        msg.setConversationType("TEMP");
        msg.setRelatedActivityId(activityId);
        messageMapper.insert(msg);
        return Result.success();
    }

    @Override
    public Result<List<Map<String, Object>>> getTempMessages(Long userId, Long activityId, Long organizerId) {
        List<Message> messages = messageMapper.findTempConversation(activityId, userId, organizerId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Message m : messages) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", m.getId());
            item.put("senderId", m.getSenderId());
            item.put("content", m.getContent());
            item.put("createdAt", m.getCreatedAt());
            item.put("isMine", m.getSenderId().equals(userId));
            result.add(item);
        }
        return Result.success(result);
    }

    @Override
    public Result<Void> deleteTempConversation(Long userId, Long activityId, Long organizerId) {
        messageMapper.deleteTempConversation(activityId, userId, organizerId);
        return Result.success();
    }
}
