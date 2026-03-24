package com.wjd.mapper;

import com.wjd.entity.RegistrationAnswer;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RegistrationAnswerMapper {

    @Insert("INSERT INTO registration_answer (registration_id, question_id, answer_text) " +
            "VALUES (#{registrationId}, #{questionId}, #{answerText})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RegistrationAnswer answer);

    @Select("SELECT * FROM registration_answer WHERE registration_id = #{registrationId} ORDER BY question_id ASC")
    List<RegistrationAnswer> findByRegistrationId(@Param("registrationId") Long registrationId);

    @Delete("DELETE FROM registration_answer WHERE registration_id = #{registrationId}")
    void deleteByRegistrationId(@Param("registrationId") Long registrationId);
}
