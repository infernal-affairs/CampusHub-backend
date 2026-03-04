package com.wjd.mapper;

import com.wjd.entity.AdminInfo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface AdminInfoMapper {

    @Select("SELECT * FROM admin_info WHERE user_id = #{userId}")
    AdminInfo findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM admin_info WHERE staff_no = #{staffNo}")
    AdminInfo findByStaffNo(@Param("staffNo") String staffNo);

    @Insert("INSERT INTO admin_info (user_id, staff_no) VALUES (#{userId}, #{staffNo})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AdminInfo adminInfo);

    @Delete("DELETE FROM admin_info WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
