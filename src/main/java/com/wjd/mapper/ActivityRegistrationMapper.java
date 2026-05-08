package com.wjd.mapper;

import com.wjd.entity.ActivityRegistration;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ActivityRegistrationMapper {

    @Select("SELECT * FROM activity_registration WHERE activity_id = #{activityId} AND user_id = #{userId}")
    ActivityRegistration findByActivityAndUser(@Param("activityId") Long activityId, @Param("userId") Long userId);

    @Insert("INSERT INTO activity_registration (activity_id, user_id, status, checkin_code) " +
            "VALUES (#{activityId}, #{userId}, #{status}, #{checkinCode})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityRegistration registration);

    @Update("UPDATE activity_registration SET status = #{status}, cancelled_at = NOW() " +
            "WHERE activity_id = #{activityId} AND user_id = #{userId}")
    void cancel(@Param("activityId") Long activityId, @Param("userId") Long userId, @Param("status") String status);

    @Select("SELECT * FROM activity_registration WHERE activity_id = #{activityId} AND status != 'CANCELLED' ORDER BY registered_at ASC")
    List<ActivityRegistration> findByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT * FROM activity_registration WHERE user_id = #{userId} AND status != 'CANCELLED' ORDER BY registered_at DESC")
    List<ActivityRegistration> findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM activity_registration WHERE activity_id = #{activityId} AND status = 'REGISTERED'")
    int countByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT * FROM activity_registration WHERE checkin_code = #{code} AND status = 'REGISTERED'")
    ActivityRegistration findByCheckinCode(@Param("code") String code);

    @Update("UPDATE activity_registration SET status = 'PENDING_REVIEW', checkin_code = #{checkinCode}, " +
            "cancelled_at = NULL, registered_at = NOW() WHERE activity_id = #{activityId} AND user_id = #{userId}")
    void reRegister(@Param("activityId") Long activityId, @Param("userId") Long userId, @Param("checkinCode") String checkinCode);

    @Update("UPDATE activity_registration SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    @Select("SELECT COUNT(*) FROM activity_registration ar " +
            "INNER JOIN activity a ON ar.activity_id = a.id " +
            "WHERE a.creator_id = #{creatorId} AND a.deleted = 0 AND ar.status = 'PENDING_REVIEW'")
    int countPendingByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT * FROM activity_registration WHERE id = #{id}")
    ActivityRegistration findById(@Param("id") Long id);

    @Delete("DELETE FROM activity_registration WHERE id = #{id}")
    void deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM activity_registration WHERE user_id = #{userId} AND status = 'REGISTERED'")
    int countRegisteredByUser(@Param("userId") Long userId);

    @Select("SELECT user_id FROM activity_registration WHERE activity_id = #{activityId} AND status IN ('REGISTERED','PENDING_REVIEW')")
    List<Long> findRegisteredUserIds(@Param("activityId") Long activityId);

    @Select("SELECT ar.activity_id, COUNT(*) AS pending_count FROM activity_registration ar " +
            "INNER JOIN activity a ON ar.activity_id = a.id " +
            "WHERE a.creator_id = #{creatorId} AND a.deleted = 0 AND ar.status = 'PENDING_REVIEW' " +
            "GROUP BY ar.activity_id")
    List<Map<String, Object>> countPendingGroupByActivity(@Param("creatorId") Long creatorId);

    @Select("SELECT COUNT(*) > 0 FROM activity_registration ar " +
            "INNER JOIN activity a ON ar.activity_id = a.id " +
            "WHERE ar.user_id = #{userId} AND a.creator_id = #{creatorId} AND ar.status != 'CANCELLED'")
    boolean existsByUserAndCreator(@Param("userId") Long userId, @Param("creatorId") Long creatorId);
}
