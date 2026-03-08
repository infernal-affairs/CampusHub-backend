package com.wjd.mapper;

import com.wjd.entity.ActivityRegistration;
import org.apache.ibatis.annotations.*;

import java.util.List;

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

    @Select("SELECT * FROM activity_registration WHERE activity_id = #{activityId} AND status = 'REGISTERED' ORDER BY registered_at ASC")
    List<ActivityRegistration> findByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT * FROM activity_registration WHERE user_id = #{userId} AND status = 'REGISTERED' ORDER BY registered_at DESC")
    List<ActivityRegistration> findByUserId(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM activity_registration WHERE activity_id = #{activityId} AND status = 'REGISTERED'")
    int countByActivityId(@Param("activityId") Long activityId);

    @Select("SELECT * FROM activity_registration WHERE checkin_code = #{code} AND status = 'REGISTERED'")
    ActivityRegistration findByCheckinCode(@Param("code") String code);

    @Update("UPDATE activity_registration SET status = 'REGISTERED', checkin_code = #{checkinCode}, " +
            "cancelled_at = NULL, registered_at = NOW() WHERE activity_id = #{activityId} AND user_id = #{userId}")
    void reRegister(@Param("activityId") Long activityId, @Param("userId") Long userId, @Param("checkinCode") String checkinCode);
}
