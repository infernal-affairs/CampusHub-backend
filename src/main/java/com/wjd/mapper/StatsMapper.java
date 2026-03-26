package com.wjd.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface StatsMapper {

    // ==================== Admin Dashboard ====================

    @Select("SELECT COUNT(*) FROM user_account")
    int totalUsers();

    @Select("SELECT r.role_code, COUNT(ur.user_id) AS cnt FROM user_role ur JOIN role r ON ur.role_id = r.id GROUP BY r.role_code")
    List<Map<String, Object>> userCountByRole();

    @Select("SELECT COUNT(*) FROM activity WHERE deleted = 0")
    int totalActivities();

    @Select("SELECT status, COUNT(*) AS cnt FROM activity WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> activityCountByStatus();

    @Select("SELECT COUNT(*) FROM user_account WHERE created_at >= DATE_FORMAT(NOW(), '%Y-%m-01')")
    int newUsersThisMonth();

    @Select("SELECT COUNT(*) FROM activity WHERE deleted = 0 AND created_at >= DATE_FORMAT(NOW(), '%Y-%m-01')")
    int newActivitiesThisMonth();

    @Select("SELECT DATE(created_at) AS day, COUNT(*) AS cnt FROM activity WHERE deleted = 0 AND created_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) GROUP BY DATE(created_at) ORDER BY day")
    List<Map<String, Object>> activityTrend30d();

    @Select("SELECT DATE(registered_at) AS day, COUNT(*) AS cnt FROM activity_registration WHERE status = 'REGISTERED' AND registered_at >= DATE_SUB(NOW(), INTERVAL 30 DAY) GROUP BY DATE(registered_at) ORDER BY day")
    List<Map<String, Object>> registrationTrend30d();

    @Select("SELECT ac.name AS category, COUNT(a.id) AS cnt FROM activity a JOIN activity_category ac ON a.category_id = ac.id WHERE a.deleted = 0 GROUP BY ac.name ORDER BY cnt DESC")
    List<Map<String, Object>> activityByCategory();

    @Select("SELECT a.id, a.title, a.current_participants FROM activity a WHERE a.deleted = 0 AND a.status IN ('APPROVED','REGISTRATION_CLOSED','IN_PROGRESS','FINISHED') ORDER BY a.current_participants DESC LIMIT 10")
    List<Map<String, Object>> topActivities();

    @Select("SELECT status, COUNT(*) AS cnt FROM user_account GROUP BY status")
    List<Map<String, Object>> userStatusDistribution();

    @Select("SELECT COUNT(*) FROM activity_registration WHERE status = 'REGISTERED'")
    int totalRegistrations();

    @Select("SELECT COUNT(*) FROM activity_checkin")
    int totalCheckins();

    @Select("SELECT COUNT(*) FROM activity WHERE deleted = 0 AND status = 'PENDING_AUDIT'")
    int pendingAuditCount();

    @Select("SELECT COUNT(*) FROM activity WHERE deleted = 0 AND status = 'IN_PROGRESS'")
    int inProgressCount();

    @Select("SELECT COALESCE(AVG(rating), 0) FROM activity_feedback")
    double avgRating();

    @Select("SELECT COUNT(DISTINCT creator_id) FROM activity WHERE deleted = 0")
    int organizerCount();

    @Select("SELECT a.id, a.title, ac.name AS categoryName, " +
            "(SELECT COUNT(*) FROM activity_registration r WHERE r.activity_id = a.id AND r.status = 'REGISTERED') AS registrationCount, " +
            "(SELECT COUNT(*) FROM activity_checkin c WHERE c.activity_id = a.id) AS checkinCount " +
            "FROM activity a LEFT JOIN activity_category ac ON a.category_id = ac.id " +
            "WHERE a.deleted = 0 ORDER BY a.created_at DESC LIMIT 10")
    List<Map<String, Object>> recentActivities();

    // ==================== Organizer Stats ====================

    @Select("SELECT COUNT(*) FROM activity WHERE creator_id = #{creatorId} AND deleted = 0")
    int countByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT COALESCE(SUM(current_participants), 0) FROM activity WHERE creator_id = #{creatorId} AND deleted = 0")
    int totalParticipantsByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT a.id, a.title, a.status AS activity_status, a.current_participants, a.max_participants, a.start_time, a.location, " +
            "(SELECT COUNT(*) FROM activity_registration r WHERE r.activity_id = a.id AND r.status = 'REGISTERED') AS reg_count, " +
            "(SELECT COUNT(*) FROM activity_registration r WHERE r.activity_id = a.id AND r.status = 'PENDING_REVIEW') AS pending_count, " +
            "(SELECT COUNT(*) FROM activity_checkin c WHERE c.activity_id = a.id) AS checkin_count, " +
            "(SELECT COALESCE(AVG(f.rating), 0) FROM activity_feedback f WHERE f.activity_id = a.id) AS avg_rating, " +
            "(SELECT COUNT(*) FROM activity_feedback f WHERE f.activity_id = a.id) AS feedback_count " +
            "FROM activity a WHERE a.creator_id = #{creatorId} AND a.deleted = 0 ORDER BY a.created_at DESC")
    List<Map<String, Object>> activityStatsByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT COALESCE(SUM(sub.reg_count), 0) FROM (" +
            "SELECT (SELECT COUNT(*) FROM activity_registration r WHERE r.activity_id = a.id AND r.status = 'REGISTERED') AS reg_count " +
            "FROM activity a WHERE a.creator_id = #{creatorId} AND a.deleted = 0) sub")
    int totalRegistrationsByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT COALESCE(SUM(sub.ck_count), 0) FROM (" +
            "SELECT (SELECT COUNT(*) FROM activity_checkin c WHERE c.activity_id = a.id) AS ck_count " +
            "FROM activity a WHERE a.creator_id = #{creatorId} AND a.deleted = 0) sub")
    int totalCheckinsByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT COALESCE(AVG(f.rating), 0) FROM activity_feedback f " +
            "INNER JOIN activity a ON f.activity_id = a.id " +
            "WHERE a.creator_id = #{creatorId} AND a.deleted = 0")
    double avgRatingByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT a.status, COUNT(*) AS cnt FROM activity a " +
            "WHERE a.creator_id = #{creatorId} AND a.deleted = 0 GROUP BY a.status")
    List<Map<String, Object>> activityStatusByCreator(@Param("creatorId") Long creatorId);

    @Select("SELECT COALESCE(SUM(sub.pending), 0) FROM (" +
            "SELECT (SELECT COUNT(*) FROM activity_registration r WHERE r.activity_id = a.id AND r.status = 'PENDING_REVIEW') AS pending " +
            "FROM activity a WHERE a.creator_id = #{creatorId} AND a.deleted = 0) sub")
    int totalPendingReviewByCreator(@Param("creatorId") Long creatorId);
}
