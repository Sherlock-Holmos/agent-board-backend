package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.RecurrenceRule;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface RecurrenceRuleMapper {

    @Insert("INSERT INTO recurrence_rule (todo_id, rrule, timezone, next_run_at, active, created_at, updated_at) " +
            "VALUES (#{todoId}, #{rrule}, #{timezone}, #{nextRunAt}, #{active}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(RecurrenceRule rule);

    @Update("UPDATE recurrence_rule SET rrule=#{rrule}, timezone=#{timezone}, next_run_at=#{nextRunAt}, active=#{active}, updated_at=#{updatedAt} " +
            "WHERE id=#{id} AND todo_id=#{todoId}")
    int update(RecurrenceRule rule);

    @Delete("DELETE FROM recurrence_rule WHERE id=#{id} AND todo_id=#{todoId}")
    int delete(@Param("id") Long id, @Param("todoId") Long todoId);

    @Select("SELECT * FROM recurrence_rule WHERE todo_id=#{todoId} ORDER BY id")
    List<RecurrenceRule> selectByTodoId(@Param("todoId") Long todoId);

    @Select("SELECT * FROM recurrence_rule WHERE id=#{id} AND todo_id=#{todoId}")
    Optional<RecurrenceRule> selectById(@Param("id") Long id, @Param("todoId") Long todoId);
}
