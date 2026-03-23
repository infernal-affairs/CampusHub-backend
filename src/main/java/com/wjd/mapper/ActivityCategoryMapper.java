package com.wjd.mapper;

import com.wjd.entity.ActivityCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityCategoryMapper {

    @Select("SELECT * FROM activity_category WHERE enabled = 1 ORDER BY sort_order ASC")
    List<ActivityCategory> findAllEnabled();

    @Select("SELECT * FROM activity_category ORDER BY sort_order ASC")
    List<ActivityCategory> findAll();

    @Select("SELECT * FROM activity_category WHERE id = #{id}")
    ActivityCategory findById(@Param("id") Integer id);

    @Select("SELECT * FROM activity_category WHERE name = #{name}")
    ActivityCategory findByName(@Param("name") String name);

    @Insert("INSERT INTO activity_category (name, description, icon, color, sort_order, enabled) " +
            "VALUES (#{name}, #{description}, #{icon}, #{color}, #{sortOrder}, #{enabled})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityCategory category);

    @Update("UPDATE activity_category SET name = #{name}, description = #{description}, icon = #{icon}, color = #{color}, " +
            "sort_order = #{sortOrder} WHERE id = #{id}")
    void update(ActivityCategory category);

    @Update("UPDATE activity_category SET enabled = #{enabled} WHERE id = #{id}")
    void updateEnabled(@Param("id") Integer id, @Param("enabled") Integer enabled);

    @Select("SELECT COUNT(*) FROM activity WHERE category_id = #{categoryId} AND deleted = 0")
    int countActivitiesByCategoryId(@Param("categoryId") Integer categoryId);

    @Delete("DELETE FROM activity_category WHERE id = #{id}")
    void deleteById(@Param("id") Integer id);
}
