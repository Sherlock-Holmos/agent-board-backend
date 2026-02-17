package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.Reminder;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface ReminderMapper {

    @Insert("INSERT INTO reminder (todo_id, remind_at, channel, status, created_at, updated_at) " +
            "VALUES (#{todoId}, #{remindAt}, #{channel}, #{status}, #{createdAt}, #{updatedAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Reminder reminder);

    @Update("UPDATE reminder SET remind_at=#{remindAt}, channel=#{channel}, status=#{status}, updated_at=#{updatedAt} " +
            "WHERE id=#{id} AND todo_id=#{todoId}")
    int update(Reminder reminder);

    @Delete("DELETE FROM reminder WHERE id=#{id} AND todo_id=#{todoId}")
    int delete(@Param("id") Long id, @Param("todoId") Long todoId);

    @Select("SELECT * FROM reminder WHERE todo_id=#{todoId} ORDER BY remind_at")
    List<Reminder> selectByTodoId(@Param("todoId") Long todoId);

    @Select("SELECT * FROM reminder WHERE id=#{id} AND todo_id=#{todoId}")
    Optional<Reminder> selectById(@Param("id") Long id, @Param("todoId") Long todoId);
}
