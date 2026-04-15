package com.wjd.mapper;

import com.wjd.entity.ActivityQa;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityQaMapper {

    @Insert("INSERT INTO activity_qa (activity_id, user_id, parent_id, content) " +
            "VALUES (#{activityId}, #{userId}, #{parentId}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityQa qa);

    @Select("SELECT q.*, u.nickname, u.avatar, " +
            "(SELECT COUNT(*) FROM activity_qa r WHERE r.parent_id = q.id) AS reply_count " +
            "FROM activity_qa q LEFT JOIN user_account u ON q.user_id = u.id " +
            "WHERE q.activity_id = #{activityId} AND q.parent_id IS NULL " +
            "ORDER BY q.created_at DESC")
    List<ActivityQa> findQuestionsByActivity(@Param("activityId") Long activityId);

    @Select("SELECT q.*, u.nickname, u.avatar " +
            "FROM activity_qa q LEFT JOIN user_account u ON q.user_id = u.id " +
            "WHERE q.parent_id = #{questionId} " +
            "ORDER BY q.created_at ASC")
    List<ActivityQa> findRepliesByQuestion(@Param("questionId") Long questionId);

    @Select("SELECT * FROM activity_qa WHERE id = #{id}")
    ActivityQa findById(@Param("id") Long id);

    @Delete("DELETE FROM activity_qa WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM activity_qa WHERE activity_id = #{activityId} AND parent_id IS NULL")
    int countQuestionsByActivity(@Param("activityId") Long activityId);
}
