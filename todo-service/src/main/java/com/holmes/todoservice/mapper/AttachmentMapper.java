package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.Attachment;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Optional;

@Mapper
public interface AttachmentMapper {

    @Insert("INSERT INTO attachment (todo_id, filename, url, mime_type, size_bytes, created_at) " +
            "VALUES (#{todoId}, #{filename}, #{url}, #{mimeType}, #{sizeBytes}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Attachment attachment);

    @Update("UPDATE attachment SET filename=#{filename}, url=#{url}, mime_type=#{mimeType}, size_bytes=#{sizeBytes} " +
            "WHERE id=#{id} AND todo_id=#{todoId}")
    int update(Attachment attachment);

    @Delete("DELETE FROM attachment WHERE id=#{id} AND todo_id=#{todoId}")
    int delete(@Param("id") Long id, @Param("todoId") Long todoId);

    @Select("SELECT * FROM attachment WHERE todo_id=#{todoId} ORDER BY created_at DESC, id DESC")
    List<Attachment> selectByTodoId(@Param("todoId") Long todoId);

    @Select("SELECT * FROM attachment WHERE id=#{id} AND todo_id=#{todoId}")
    Optional<Attachment> selectById(@Param("id") Long id, @Param("todoId") Long todoId);
}
