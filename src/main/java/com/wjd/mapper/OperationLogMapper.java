package com.wjd.mapper;

import com.wjd.entity.OperationLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface OperationLogMapper {

    @Insert("INSERT INTO operation_log (user_id, operation_type, target_type, target_id, before_value, after_value, ip_address) " +
            "VALUES (#{userId}, #{operationType}, #{targetType}, #{targetId}, #{beforeValue}, #{afterValue}, #{ipAddress})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(OperationLog log);

    @Select("SELECT * FROM operation_log ORDER BY created_at DESC LIMIT #{offset}, #{limit}")
    List<OperationLog> findAll(@Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM operation_log")
    long countAll();

    @Select("SELECT * FROM operation_log WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{offset}, #{limit}")
    List<OperationLog> findByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);
}
