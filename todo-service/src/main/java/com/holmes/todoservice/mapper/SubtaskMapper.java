package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.Subtask;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface SubtaskMapper {

    @Insert("INSERT INTO subtask (todo_id, title, completed, sort_order, created_at, updated_at, deleted) " +
            "VALUES (#{todoId}, #{title}, #{completed}, #{sortOrder}, #{createdAt}, #{updatedAt}, #{deleted})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Subtask subtask);

    @Update("UPDATE subtask SET title=#{title}, completed=#{completed}, sort_order=#{sortOrder}, updated_at=#{updatedAt} " +
            "WHERE id=#{id} AND todo_id=#{todoId} AND deleted=false")
    int update(Subtask subtask);

    @Update("UPDATE subtask SET deleted=true, updated_at=NOW() WHERE id=#{id} AND todo_id=#{todoId}")
    int softDelete(@Param("id") Long id, @Param("todoId") Long todoId);

    @Select("SELECT * FROM subtask WHERE todo_id=#{todoId} AND deleted=false ORDER BY sort_order, id")
    List<Subtask> selectByTodoId(@Param("todoId") Long todoId);

    @Select("SELECT * FROM subtask WHERE id=#{id} AND todo_id=#{todoId} AND deleted=false")
    Optional<Subtask> selectById(@Param("id") Long id, @Param("todoId") Long todoId);
}
