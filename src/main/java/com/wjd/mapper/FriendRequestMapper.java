package com.wjd.mapper;

import com.wjd.entity.FriendRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface FriendRequestMapper {

    @Insert("INSERT INTO friend_request (from_user_id, to_user_id, status) VALUES (#{fromUserId}, #{toUserId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FriendRequest request);

    @Select("SELECT * FROM friend_request WHERE id = #{id}")
    FriendRequest findById(@Param("id") Long id);

    @Select("SELECT * FROM friend_request WHERE to_user_id = #{userId} AND status = 'PENDING' ORDER BY created_at DESC")
    List<FriendRequest> findPendingByToUser(@Param("userId") Long userId);

    @Select("SELECT * FROM friend_request WHERE from_user_id = #{userId} ORDER BY created_at DESC")
    List<FriendRequest> findByFromUser(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM friend_request WHERE to_user_id = #{userId} AND status = 'PENDING'")
    int countPending(@Param("userId") Long userId);

    @Select("SELECT * FROM friend_request WHERE " +
            "((from_user_id = #{userA} AND to_user_id = #{userB}) OR (from_user_id = #{userB} AND to_user_id = #{userA})) " +
            "AND status = 'PENDING' LIMIT 1")
    FriendRequest findPendingBetween(@Param("userA") Long userA, @Param("userB") Long userB);

    @Update("UPDATE friend_request SET status = #{status} WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") String status);
}
