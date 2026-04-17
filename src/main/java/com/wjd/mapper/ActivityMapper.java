package com.wjd.mapper;

import com.wjd.entity.Activity;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ActivityMapper {

    @Select("SELECT * FROM activity WHERE id = #{id} AND deleted = 0")
    Activity findById(@Param("id") Long id);

    @Insert("INSERT INTO activity (title, description, category_id, location, start_time, end_time, " +
            "registration_start, registration_end, max_participants, current_participants, status, " +
            "poster_url, creator_id, version, deleted) " +
            "VALUES (#{title}, #{description}, #{categoryId}, #{location}, #{startTime}, #{endTime}, " +
            "#{registrationStart}, #{registrationEnd}, #{maxParticipants}, 0, #{status}, " +
            "#{posterUrl}, #{creatorId}, 0, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Activity activity);

    @Update("UPDATE activity SET title = #{title}, description = #{description}, category_id = #{categoryId}, " +
            "location = #{location}, start_time = #{startTime}, end_time = #{endTime}, " +
            "registration_start = #{registrationStart}, registration_end = #{registrationEnd}, " +
            "max_participants = #{maxParticipants}, poster_url = #{posterUrl} WHERE id = #{id} AND deleted = 0")
    void update(Activity activity);

    @Update("UPDATE activity SET status = #{status} WHERE id = #{id} AND deleted = 0")
    void updateStatus(@Param("id") Long id, @Param("status") String status);

    @Update("UPDATE activity SET status = #{status}, reject_reason = #{reason} WHERE id = #{id} AND deleted = 0")
    void updateStatusWithReason(@Param("id") Long id, @Param("status") String status, @Param("reason") String reason);

    @Update("UPDATE activity SET deleted = 1 WHERE id = #{id}")
    void softDelete(@Param("id") Long id);

    // Dynamic queries in XML
    List<Activity> listPublic(@Param("categoryId") Integer categoryId,
                              @Param("keyword") String keyword,
                              @Param("offset") int offset,
                              @Param("limit") int limit);

    Long countPublic(@Param("categoryId") Integer categoryId,
                     @Param("keyword") String keyword);

    @Select("SELECT * FROM activity WHERE creator_id = #{creatorId} AND deleted = 0 ORDER BY created_at DESC")
    List<Activity> findByCreatorId(@Param("creatorId") Long creatorId);

    @Select("SELECT * FROM activity WHERE status = 'PENDING_AUDIT' AND deleted = 0 ORDER BY created_at ASC")
    List<Activity> findPendingAudit();

    @Select("SELECT * FROM activity WHERE deleted = 0 ORDER BY created_at DESC")
    List<Activity> findAll();

    @Update("UPDATE activity SET current_participants = current_participants + 1, version = version + 1 WHERE id = #{id} AND deleted = 0 AND version = #{version} AND current_participants < max_participants")
    int incrementParticipantsWithVersion(@Param("id") Long id, @Param("version") Integer version);

    @Update("UPDATE activity SET current_participants = current_participants + 1 WHERE id = #{id} AND deleted = 0")
    void incrementParticipants(@Param("id") Long id);

    @Update("UPDATE activity SET current_participants = GREATEST(current_participants - 1, 0) WHERE id = #{id} AND deleted = 0")
    void decrementParticipants(@Param("id") Long id);

    @Select("SELECT * FROM activity WHERE deleted = 0 AND status IN ('APPROVED','IN_PROGRESS','REGISTRATION_CLOSED') ORDER BY current_participants DESC, created_at DESC LIMIT #{limit}")
    List<Activity> findApprovedWithPoster(@Param("limit") int limit);

    @Select("SELECT a.id, a.title, a.location, a.start_time AS startTime, a.poster_url AS posterUrl " +
            "FROM activity a INNER JOIN activity_registration ar ON a.id = ar.activity_id " +
            "WHERE ar.user_id = #{userId} AND ar.status = 'REGISTERED' AND a.deleted = 0 " +
            "AND a.status IN ('APPROVED','IN_PROGRESS','REGISTRATION_CLOSED') " +
            "AND a.start_time >= NOW() ORDER BY a.start_time ASC LIMIT #{limit}")
    List<Map<String, Object>> findUpcomingByUser(@Param("userId") Long userId, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM activity WHERE creator_id = #{creatorId} AND deleted = 0")
    int countByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT COUNT(*) FROM activity WHERE status = 'PENDING_AUDIT' AND deleted = 0")
    int countPendingAudit();

    @Select("SELECT COUNT(*) FROM user_account WHERE status = 'ACTIVE'")
    int countTotalUsers();

    @Update("UPDATE activity SET start_time = #{startTime}, end_time = #{endTime}, registration_end = #{registrationEnd}, " +
            "location = #{location}, max_participants = #{maxParticipants} WHERE id = #{id} AND deleted = 0")
    void updatePartial(Activity activity);

    @Update("UPDATE activity SET status = 'REGISTRATION_CLOSED' WHERE deleted = 0 AND status = 'APPROVED' AND registration_end IS NOT NULL AND registration_end <= NOW()")
    int closeExpiredRegistrations();

    @Update("UPDATE activity SET status = 'IN_PROGRESS' WHERE deleted = 0 AND status IN ('APPROVED','REGISTRATION_CLOSED') AND start_time <= NOW()")
    int startBegunActivities();

    @Update("UPDATE activity SET status = 'FINISHED' WHERE deleted = 0 AND status = 'IN_PROGRESS' AND end_time <= NOW()")
    int finishEndedActivities();

    @Select("SELECT * FROM activity WHERE deleted = 0 " +
            "AND status IN ('APPROVED','REGISTRATION_CLOSED') " +
            "AND start_time > NOW() AND start_time <= DATE_ADD(NOW(), INTERVAL #{minutes} MINUTE)")
    List<Activity> findStartingSoon(@Param("minutes") int minutes);
}
