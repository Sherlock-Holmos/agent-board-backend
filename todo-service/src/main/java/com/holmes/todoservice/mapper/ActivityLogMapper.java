package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.ActivityLog;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityLogMapper {

    @Insert("INSERT INTO activity_log (todo_id, user_id, action, payload, created_at) " +
            "VALUES (#{todoId}, #{userId}, #{action}, #{payload}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ActivityLog log);

    @Select("SELECT * FROM activity_log WHERE todo_id=#{todoId} ORDER BY created_at DESC, id DESC")
    List<ActivityLog> selectByTodoId(@Param("todoId") Long todoId);

    @Select("SELECT * FROM activity_log WHERE user_id=#{userId} ORDER BY created_at DESC, id DESC LIMIT #{limit}")
    List<ActivityLog> selectRecentByUser(@Param("userId") Long userId, @Param("limit") int limit);
}
