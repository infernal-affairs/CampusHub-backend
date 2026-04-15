package com.wjd.mapper;

import com.wjd.entity.Friendship;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FriendshipMapper {

    @Insert("INSERT INTO friendship (user_id, friend_id, remark) VALUES (#{userId}, #{friendId}, #{remark})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Friendship friendship);

    @Select("SELECT * FROM friendship WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<Friendship> findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM friendship WHERE user_id = #{userId} AND friend_id = #{friendId}")
    Friendship findByUserAndFriend(@Param("userId") Long userId, @Param("friendId") Long friendId);

    @Update("UPDATE friendship SET remark = #{remark} WHERE user_id = #{userId} AND friend_id = #{friendId}")
    int updateRemark(@Param("userId") Long userId, @Param("friendId") Long friendId, @Param("remark") String remark);

    @Delete("DELETE FROM friendship WHERE (user_id = #{userA} AND friend_id = #{userB}) OR (user_id = #{userB} AND friend_id = #{userA})")
    int deleteBoth(@Param("userA") Long userA, @Param("userB") Long userB);

    @Select("SELECT COUNT(*) > 0 FROM friendship WHERE user_id = #{userId} AND friend_id = #{friendId}")
    boolean areFriends(@Param("userId") Long userId, @Param("friendId") Long friendId);
}
