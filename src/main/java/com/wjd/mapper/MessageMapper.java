package com.wjd.mapper;

import com.wjd.entity.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface MessageMapper {

    @Insert("INSERT INTO message (sender_id, receiver_id, content, content_type, conversation_type, related_activity_id) " +
            "VALUES (#{senderId}, #{receiverId}, #{content}, #{contentType}, #{conversationType}, #{relatedActivityId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Message message);

    // 好友对话消息（排除当前用户已逻辑删除的）
    @Select("SELECT * FROM message WHERE conversation_type = 'FRIEND' AND " +
            "((sender_id = #{userId} AND receiver_id = #{friendId} AND deleted_by_sender = 0) OR " +
            " (sender_id = #{friendId} AND receiver_id = #{userId} AND deleted_by_receiver = 0)) " +
            "ORDER BY created_at ASC")
    List<Message> findFriendConversation(@Param("userId") Long userId, @Param("friendId") Long friendId);

    // 标记好友对话已读
    @Update("UPDATE message SET is_read = 1 WHERE sender_id = #{friendId} AND receiver_id = #{userId} " +
            "AND conversation_type = 'FRIEND' AND is_read = 0")
    int markConversationRead(@Param("userId") Long userId, @Param("friendId") Long friendId);

    // 好友私信未读数（排除逻辑删除的）
    @Select("SELECT COUNT(*) FROM message WHERE receiver_id = #{userId} AND is_read = 0 " +
            "AND conversation_type = 'FRIEND' AND deleted_by_receiver = 0")
    int countUnread(@Param("userId") Long userId);

    // 好友对话列表
    @Select("SELECT c.other_user_id AS otherUserId, " +
            "       c.last_content AS lastContent, " +
            "       c.last_content_type AS lastContentType, " +
            "       c.last_time AS lastTime, " +
            "       IFNULL(u.cnt, 0) AS unreadCount " +
            "FROM (" +
            "  SELECT other_user_id, " +
            "         SUBSTRING_INDEX(GROUP_CONCAT(content ORDER BY created_at DESC SEPARATOR '|||'), '|||', 1) AS last_content, " +
            "         SUBSTRING_INDEX(GROUP_CONCAT(content_type ORDER BY created_at DESC SEPARATOR '|||'), '|||', 1) AS last_content_type, " +
            "         MAX(created_at) AS last_time " +
            "  FROM (" +
            "    SELECT CASE WHEN sender_id = #{userId} THEN receiver_id ELSE sender_id END AS other_user_id, " +
            "           content, content_type, created_at " +
            "    FROM message WHERE conversation_type = 'FRIEND' AND " +
            "      ((sender_id = #{userId} AND deleted_by_sender = 0) OR (receiver_id = #{userId} AND deleted_by_receiver = 0))" +
            "  ) t GROUP BY other_user_id" +
            ") c " +
            "LEFT JOIN (" +
            "  SELECT sender_id, COUNT(*) AS cnt FROM message " +
            "  WHERE receiver_id = #{userId} AND is_read = 0 AND conversation_type = 'FRIEND' AND deleted_by_receiver = 0 GROUP BY sender_id" +
            ") u ON c.other_user_id = u.sender_id " +
            "ORDER BY c.last_time DESC")
    List<Map<String, Object>> findConversations(@Param("userId") Long userId);

    // 单方逻辑删除：当前用户是sender的标记deleted_by_sender=1，是receiver的标记deleted_by_receiver=1
    @Update("UPDATE message SET deleted_by_sender = 1 WHERE sender_id = #{userId} AND receiver_id = #{friendId} AND conversation_type = 'FRIEND'")
    int logicalDeleteBySender(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Update("UPDATE message SET deleted_by_receiver = 1 WHERE receiver_id = #{userId} AND sender_id = #{friendId} AND conversation_type = 'FRIEND'")
    int logicalDeleteByReceiver(@Param("userId") Long userId, @Param("friendId") Long friendId);

    // 双方都删除 → 物理删除
    @Delete("DELETE FROM message WHERE conversation_type = 'FRIEND' AND deleted_by_sender = 1 AND deleted_by_receiver = 1 " +
            "AND ((sender_id = #{userA} AND receiver_id = #{userB}) OR (sender_id = #{userB} AND receiver_id = #{userA}))")
    int physicalDeleteBothDeleted(@Param("userA") Long userA, @Param("userB") Long userB);

    // 删除好友：物理删除两人所有聊天记录
    @Delete("DELETE FROM message WHERE conversation_type = 'FRIEND' AND " +
            "((sender_id = #{userA} AND receiver_id = #{userB}) OR (sender_id = #{userB} AND receiver_id = #{userA}))")
    int physicalDeleteAll(@Param("userA") Long userA, @Param("userB") Long userB);

    // 临时对话消息
    @Select("SELECT * FROM message WHERE conversation_type = 'TEMP' AND related_activity_id = #{activityId} " +
            "AND ((sender_id = #{userA} AND receiver_id = #{userB}) OR (sender_id = #{userB} AND receiver_id = #{userA})) " +
            "ORDER BY created_at ASC")
    List<Message> findTempConversation(@Param("activityId") Long activityId, @Param("userA") Long userA, @Param("userB") Long userB);

    // 删除临时对话所有消息
    @Delete("DELETE FROM message WHERE conversation_type = 'TEMP' AND related_activity_id = #{activityId} " +
            "AND ((sender_id = #{userA} AND receiver_id = #{userB}) OR (sender_id = #{userB} AND receiver_id = #{userA}))")
    int deleteTempConversation(@Param("activityId") Long activityId, @Param("userA") Long userA, @Param("userB") Long userB);
}
