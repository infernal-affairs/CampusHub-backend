package com.wjd.mapper;

import com.wjd.entity.OrganizerInfo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface OrganizerInfoMapper {

    @Select("SELECT * FROM organizer_info WHERE user_id = #{userId}")
    OrganizerInfo findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM organizer_info WHERE staff_no = #{staffNo}")
    OrganizerInfo findByStaffNo(@Param("staffNo") String staffNo);

    @Insert("INSERT INTO organizer_info (user_id, staff_no, department) VALUES (#{userId}, #{staffNo}, #{department})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OrganizerInfo organizerInfo);

    @Delete("DELETE FROM organizer_info WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
