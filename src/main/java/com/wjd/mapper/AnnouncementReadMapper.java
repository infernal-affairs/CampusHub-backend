package com.wjd.mapper;

import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface AnnouncementReadMapper {

    @Select("SELECT COUNT(*) FROM announcement a WHERE a.status = 1 AND (a.expire_time IS NULL OR a.expire_time > NOW()) " +
            "AND a.id NOT IN (SELECT announcement_id FROM user_announcement_read WHERE user_id = #{userId})")
    int countUnreadByUser(@Param("userId") Long userId);

    @Insert("INSERT IGNORE INTO user_announcement_read (user_id, announcement_id) VALUES (#{userId}, #{announcementId})")
    int markRead(@Param("userId") Long userId, @Param("announcementId") Long announcementId);

    @Insert("<script>INSERT IGNORE INTO user_announcement_read (user_id, announcement_id) " +
            "SELECT #{userId}, a.id FROM announcement a WHERE a.status = 1 AND (a.expire_time IS NULL OR a.expire_time > NOW()) " +
            "AND a.id NOT IN (SELECT announcement_id FROM user_announcement_read WHERE user_id = #{userId})</script>")
    int markAllRead(@Param("userId") Long userId);

    @Select("SELECT announcement_id FROM user_announcement_read WHERE user_id = #{userId}")
    List<Long> findReadIdsByUser(@Param("userId") Long userId);
}
