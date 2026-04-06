package com.wjd.mapper;

import com.wjd.entity.Notification;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface NotificationMapper {

    @Insert("INSERT INTO notification (user_id, title, content, type, related_id) " +
            "VALUES (#{userId}, #{title}, #{content}, #{type}, #{relatedId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Notification notification);

    @Select("SELECT * FROM notification WHERE user_id = #{userId} ORDER BY is_read ASC, created_at DESC")
    List<Notification> findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM notification WHERE user_id = #{userId} AND is_read = 0")
    int countUnread(@Param("userId") Long userId);

    @Update("UPDATE notification SET is_read = 1 WHERE id = #{id} AND user_id = #{userId}")
    void markRead(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE notification SET is_read = 1 WHERE user_id = #{userId}")
    void markAllRead(@Param("userId") Long userId);

    @Delete("DELETE FROM notification WHERE user_id = #{userId} AND is_read = 1")
    void deleteAllRead(@Param("userId") Long userId);
}
