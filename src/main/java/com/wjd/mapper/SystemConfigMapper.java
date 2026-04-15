package com.wjd.mapper;

import com.wjd.entity.SystemConfig;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SystemConfigMapper {

    @Select("SELECT * FROM system_config ORDER BY config_key ASC")
    List<SystemConfig> findAll();

    @Select("SELECT * FROM system_config WHERE config_key = #{key}")
    SystemConfig findByKey(@Param("key") String key);

    @Insert("INSERT INTO system_config (config_key, config_value, description) VALUES (#{configKey}, #{configValue}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(SystemConfig config);

    @Update("UPDATE system_config SET config_value = #{configValue}, description = #{description} WHERE config_key = #{configKey}")
    int updateByKey(SystemConfig config);

    @Delete("DELETE FROM system_config WHERE config_key = #{key}")
    int deleteByKey(@Param("key") String key);
}
