package com.wjd.mapper;

import com.wjd.entity.Announcement;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AnnouncementMapper {

    @Select("SELECT * FROM announcement WHERE id = #{id}")
    Announcement findById(@Param("id") Long id);

    @Select("SELECT * FROM announcement WHERE status = 1 AND (expire_time IS NULL OR expire_time > NOW()) ORDER BY pinned DESC, sort_order ASC, created_at DESC")
    List<Announcement> findActive();

    @Select("SELECT * FROM announcement ORDER BY pinned DESC, created_at DESC")
    List<Announcement> findAll();

    @Insert("INSERT INTO announcement (title, content, type, pinned, status, expire_time, sort_order, creator_id) " +
            "VALUES (#{title}, #{content}, #{type}, #{pinned}, #{status}, #{expireTime}, #{sortOrder}, #{creatorId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Announcement announcement);

    @Update("UPDATE announcement SET title = #{title}, content = #{content}, type = #{type}, " +
            "pinned = #{pinned}, expire_time = #{expireTime}, sort_order = #{sortOrder} WHERE id = #{id}")
    void update(Announcement announcement);

    @Update("UPDATE announcement SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM announcement WHERE id = #{id}")
    void delete(@Param("id") Long id);
}
