package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.TodoList;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TodoListMapper {

    @Select("SELECT * FROM todo_list WHERE user_id=#{userId} AND name=#{name} AND deleted=false")
    Optional<TodoList> findByUserAndName(@Param("userId") Long userId, @Param("name") String name);

    @Insert("INSERT INTO todo_list (user_id, name, color, sort_order, created_at, updated_at, deleted) " +
            "VALUES (#{userId}, #{name}, #{color}, #{sortOrder}, #{createdAt}, #{updatedAt}, #{deleted})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TodoList list);

    @Select("SELECT name FROM todo_list WHERE user_id=#{userId} AND deleted=false ORDER BY sort_order, id")
    List<String> selectNamesByUser(@Param("userId") Long userId);
}
