package com.wjd.mapper;

import com.wjd.entity.ActivitySummary;
import org.apache.ibatis.annotations.*;

@Mapper
public interface ActivitySummaryMapper {

    @Insert("INSERT INTO activity_summary (activity_id, creator_id, content, images) " +
            "VALUES (#{activityId}, #{creatorId}, #{content}, #{images})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivitySummary summary);

    @Update("UPDATE activity_summary SET content = #{content}, images = #{images} " +
            "WHERE activity_id = #{activityId} AND creator_id = #{creatorId}")
    int update(ActivitySummary summary);

    @Select("SELECT * FROM activity_summary WHERE activity_id = #{activityId}")
    ActivitySummary findByActivityId(@Param("activityId") Long activityId);
}
