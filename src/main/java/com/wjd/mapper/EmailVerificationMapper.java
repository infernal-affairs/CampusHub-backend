package com.wjd.mapper;

import com.wjd.entity.EmailVerification;
import org.apache.ibatis.annotations.*;

@Mapper
public interface EmailVerificationMapper {

    @Insert("INSERT INTO email_verification (email, code, type, expired_at) " +
            "VALUES (#{email}, #{code}, #{type}, #{expiredAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(EmailVerification verification);

    @Select("SELECT * FROM email_verification WHERE email = #{email} AND type = #{type} ORDER BY created_at DESC LIMIT 1")
    EmailVerification findLatestByEmailAndType(@Param("email") String email, @Param("type") int type);

    @Update("UPDATE email_verification SET used = 1 WHERE id = #{id}")
    void markAsUsed(@Param("id") Long id);
}
