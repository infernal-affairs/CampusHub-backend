package com.wjd.mapper;

import com.wjd.entity.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface RoleMapper {

    @Select("SELECT * FROM role WHERE role_code = #{code}")
    Role findByCode(@Param("code") String code);
}
