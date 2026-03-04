package com.wjd.mapper;

import com.wjd.entity.StudentInfo;
import org.apache.ibatis.annotations.*;

@Mapper
public interface StudentInfoMapper {

    @Select("SELECT * FROM student_info WHERE user_id = #{userId}")
    StudentInfo findByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM student_info WHERE student_no = #{studentNo}")
    StudentInfo findByStudentNo(@Param("studentNo") String studentNo);

    @Insert("INSERT INTO student_info (user_id, student_no, class_name, enrollment_year) " +
            "VALUES (#{userId}, #{studentNo}, #{className}, #{enrollmentYear})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(StudentInfo studentInfo);
}
