package com.wjd.mapper;

import com.wjd.entity.UserRole;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserRoleMapper {

    @Insert("INSERT INTO user_role (user_id, role_id) VALUES (#{userId}, #{roleId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(UserRole userRole);

    @Select("SELECT r.role_code FROM user_role ur INNER JOIN role r ON ur.role_id = r.id WHERE ur.user_id = #{userId}")
    List<String> findRoleCodesByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM user_role WHERE user_id = #{userId} AND role_id = #{roleId}")
    int deleteByUserIdAndRoleId(@Param("userId") Long userId, @Param("roleId") Integer roleId);

    @Select("SELECT ur.user_id FROM user_role ur INNER JOIN role r ON ur.role_id = r.id WHERE r.role_code = #{roleCode}")
    List<Long> findUserIdsByRoleCode(@Param("roleCode") String roleCode);
}
