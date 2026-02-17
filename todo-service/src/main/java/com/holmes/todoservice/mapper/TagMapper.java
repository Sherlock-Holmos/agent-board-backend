package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.Tag;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TagMapper {

    @Select("SELECT * FROM tag WHERE user_id=#{userId} AND name=#{name} AND deleted=false")
    Optional<Tag> findByUserAndName(@Param("userId") Long userId, @Param("name") String name);

    @Insert("INSERT INTO tag (user_id, name, color, created_at, updated_at, deleted) " +
            "VALUES (#{userId}, #{name}, #{color}, #{createdAt}, #{updatedAt}, #{deleted})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Tag tag);

    @Select("SELECT name FROM tag WHERE user_id=#{userId} AND deleted=false ORDER BY name")
    List<String> selectNamesByUser(@Param("userId") Long userId);

    @Select({
            "<script>",
            "SELECT id, name FROM tag",
            "WHERE user_id=#{userId} AND deleted=false",
            "AND name IN",
            "<foreach collection='names' item='name' open='(' separator=',' close=')'>",
            "#{name}",
            "</foreach>",
            "</script>"
    })
    List<Tag> selectByUserAndNames(@Param("userId") Long userId, @Param("names") List<String> names);
}
