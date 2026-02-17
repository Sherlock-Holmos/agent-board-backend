package com.holmes.todoservice.mapper;

import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface TodoTagMapper {

    @Delete("DELETE FROM todo_tag WHERE todo_id=#{todoId}")
    int deleteByTodoId(@Param("todoId") Long todoId);

    @Insert({
            "<script>",
            "INSERT INTO todo_tag (todo_id, tag_id, created_at) VALUES",
            "<foreach collection='tagIds' item='tagId' separator=','>",
            "(#{todoId}, #{tagId}, NOW())",
            "</foreach>",
            "</script>"
    })
    int insertBatch(@Param("todoId") Long todoId, @Param("tagIds") List<Long> tagIds);
}
