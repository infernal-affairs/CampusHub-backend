package com.wjd.mapper;

import com.wjd.entity.ActivityCheckin;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityCheckinMapper {

    @Select("SELECT * FROM activity_checkin WHERE activity_id = #{activityId} AND user_id = #{userId}")
    ActivityCheckin findByActivityAndUser(@Param("activityId") Long activityId, @Param("userId") Long userId);

    @Insert("INSERT INTO activity_checkin (activity_id, user_id, checkin_type) " +
            "VALUES (#{activityId}, #{userId}, #{checkinType})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityCheckin checkin);

    @Select("SELECT COUNT(*) FROM activity_checkin WHERE activity_id = #{activityId}")
    int countByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT * FROM activity_checkin WHERE activity_id = #{activityId} ORDER BY checkin_time ASC")
    List<ActivityCheckin> findByActivityId(@Param("activityId") Long activityId);

    @Delete("DELETE FROM activity_checkin WHERE activity_id = #{activityId} AND user_id = #{userId}")
    void deleteByActivityAndUser(@Param("activityId") Long activityId, @Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM activity_checkin WHERE user_id = #{userId}")
    int countByUser(@Param("userId") Long userId);

    @Select("SELECT user_id FROM activity_checkin WHERE activity_id = #{activityId}")
    List<Long> findCheckedInUserIds(@Param("activityId") Long activityId);
}
