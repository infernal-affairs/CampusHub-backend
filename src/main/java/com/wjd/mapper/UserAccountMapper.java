package com.wjd.mapper;

import com.wjd.entity.UserAccount;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

@Mapper
public interface UserAccountMapper {

    @Select("SELECT * FROM user_account WHERE username = #{account} OR phone = #{account} OR email = #{account} LIMIT 1")
    UserAccount findByAccount(@Param("account") String account);

    @Select("SELECT ua.* FROM user_account ua INNER JOIN student_info si ON ua.id = si.user_id WHERE si.student_no = #{studentNo}")
    UserAccount findByStudentNo(@Param("studentNo") String studentNo);

    @Select("SELECT ua.* FROM user_account ua INNER JOIN organizer_info oi ON ua.id = oi.user_id WHERE oi.staff_no = #{staffNo} " +
            "UNION " +
            "SELECT ua.* FROM user_account ua INNER JOIN admin_info ai ON ua.id = ai.user_id WHERE ai.staff_no = #{staffNo} LIMIT 1")
    UserAccount findByStaffNo(@Param("staffNo") String staffNo);

    @Select("SELECT * FROM user_account WHERE username = #{username}")
    UserAccount findByUsername(@Param("username") String username);

    @Select("SELECT * FROM user_account WHERE email = #{email}")
    UserAccount findByEmail(@Param("email") String email);

    @Insert("INSERT INTO user_account (username, password, phone, email, real_name, gender, nickname, avatar, status) " +
            "VALUES (#{username}, #{password}, #{phone}, #{email}, #{realName}, #{gender}, #{nickname}, #{avatar}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserAccount user);

    @Update("UPDATE user_account SET login_fail_count = #{failCount} WHERE id = #{id}")
    void updateLoginFailCount(@Param("id") Long id, @Param("failCount") int failCount);

    @Update("UPDATE user_account SET login_fail_count = 0 WHERE id = #{id}")
    void resetLoginFailCount(@Param("id") Long id);

    @Update("UPDATE user_account SET status = #{status} WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") int status);

    @Update("UPDATE user_account SET status = #{status}, lock_time = #{lockTime} WHERE id = #{id}")
    void updateStatusAndLockTime(@Param("id") Long id, @Param("status") int status, @Param("lockTime") LocalDateTime lockTime);

    @Update("UPDATE user_account SET password = #{password} WHERE id = #{id}")
    void updatePassword(@Param("id") Long id, @Param("password") String password);
}
