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

    @Update("UPDATE activity SET current_participants = current_participants + 1 WHERE id = #{id} AND deleted = 0")
    void incrementParticipants(@Param("id") Long id);

    @Update("UPDATE activity SET current_participants = GREATEST(current_participants - 1, 0) WHERE id = #{id} AND deleted = 0")
    void decrementParticipants(@Param("id") Long id);

    @Select("SELECT * FROM activity WHERE deleted = 0 AND status IN ('APPROVED','IN_PROGRESS','REGISTRATION_CLOSED') AND poster_url IS NOT NULL AND poster_url != '' ORDER BY created_at DESC LIMIT #{limit}")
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
}
