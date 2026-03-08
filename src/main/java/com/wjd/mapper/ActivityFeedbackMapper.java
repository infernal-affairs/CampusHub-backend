package com.wjd.mapper;

import com.wjd.entity.ActivityFeedback;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityFeedbackMapper {

    @Insert("INSERT INTO activity_feedback (activity_id, user_id, rating, comment) " +
            "VALUES (#{activityId}, #{userId}, #{rating}, #{comment})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityFeedback feedback);

    @Select("SELECT * FROM activity_feedback WHERE activity_id = #{activityId} ORDER BY created_at DESC")
    List<ActivityFeedback> findByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT * FROM activity_feedback WHERE activity_id = #{activityId} AND user_id = #{userId}")
    ActivityFeedback findByActivityAndUser(@Param("activityId") Long activityId, @Param("userId") Long userId);

    @Select("SELECT AVG(rating) FROM activity_feedback WHERE activity_id = #{activityId}")
    Double getAvgRating(@Param("activityId") Long activityId);
}
