package com.wjd.mapper;

import com.wjd.entity.ActivityQuestion;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityQuestionMapper {

    @Insert("INSERT INTO activity_question (activity_id, question_text, sort_order, required) " +
            "VALUES (#{activityId}, #{questionText}, #{sortOrder}, #{required})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityQuestion question);

    @Select("SELECT * FROM activity_question WHERE activity_id = #{activityId} ORDER BY sort_order ASC")
    List<ActivityQuestion> findByActivityId(@Param("activityId") Long activityId);

    @Delete("DELETE FROM activity_question WHERE activity_id = #{activityId}")
    void deleteByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT COUNT(*) FROM activity_question WHERE activity_id = #{activityId}")
    int countByActivityId(@Param("activityId") Long activityId);
}
