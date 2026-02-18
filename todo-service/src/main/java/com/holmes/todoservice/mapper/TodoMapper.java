package com.holmes.todoservice.mapper;

import com.holmes.todoservice.entity.Todo;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Mapper
public interface TodoMapper {

    // 基础CRUD
        @Insert("INSERT INTO todo (user_id, list_id, title, description, list_name, tags, completed, priority, due_date, due_at, estimated_minutes, effort_level, context, location, energy_required, deadline_strict, importance_weight, created_at, updated_at, deleted) " +
            "VALUES (#{userId}, #{listId}, #{title}, #{description}, #{listName}, #{tags}, #{completed}, #{priority}, #{dueDate}, #{dueAt}, #{estimatedMinutes}, #{effortLevel}, #{context}, #{location}, #{energyRequired}, #{deadlineStrict}, #{importanceWeight}, #{createdAt}, #{updatedAt}, #{deleted})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Todo todo);

        @Update("UPDATE todo SET list_id=#{listId}, title=#{title}, description=#{description}, list_name=#{listName}, tags=#{tags}, completed=#{completed}, " +
            "priority=#{priority}, due_date=#{dueDate}, due_at=#{dueAt}, estimated_minutes=#{estimatedMinutes}, effort_level=#{effortLevel}, context=#{context}, location=#{location}, " +
            "energy_required=#{energyRequired}, deadline_strict=#{deadlineStrict}, importance_weight=#{importanceWeight}, updated_at=#{updatedAt} WHERE id=#{id} AND user_id=#{userId}")
    int update(Todo todo);

    @Update("UPDATE todo SET deleted=true, updated_at=NOW() WHERE id=#{id} AND user_id=#{userId}")
    int softDelete(@Param("id") Long id, @Param("userId") Long userId);

        @Update("UPDATE todo SET deleted=false, updated_at=NOW() WHERE id=#{id} AND user_id=#{userId}")
        int restore(@Param("id") Long id, @Param("userId") Long userId);

        @Delete("DELETE FROM todo WHERE id=#{id} AND user_id=#{userId}")
        int hardDelete(@Param("id") Long id, @Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE id=#{id} AND user_id=#{userId} AND deleted=false")
    Optional<Todo> selectById(@Param("id") Long id, @Param("userId") Long userId);

    // 核心查询（对应截图左侧导航）
    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND deleted=false ORDER BY COALESCE(due_at, due_date), id")
    List<Todo> selectAll(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND completed=false AND deleted=false ORDER BY COALESCE(due_at, due_date), id")
    List<Todo> selectActive(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND DATE(COALESCE(due_at, due_date)) = CURRENT_DATE AND completed=false AND deleted=false ORDER BY COALESCE(due_at, due_date), id")
    List<Todo> selectToday(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND DATE(COALESCE(due_at, due_date)) BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL 7 DAY AND completed=false AND deleted=false ORDER BY COALESCE(due_at, due_date)")
    List<Todo> selectNext7Days(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND list_name='收集箱' AND completed=false AND deleted=false ORDER BY COALESCE(due_at, due_date), id")
    List<Todo> selectInbox(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND completed=true AND deleted=false ORDER BY updated_at DESC")
    List<Todo> selectCompleted(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND deleted=true ORDER BY updated_at DESC")
    List<Todo> selectDeleted(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND due_at IS NULL AND due_date IS NULL AND completed=false AND deleted=false ORDER BY id")
    List<Todo> selectNoDate(@Param("userId") Long userId);

    // 清单查询
    @Select("SELECT DISTINCT list_name FROM todo WHERE user_id=#{userId} AND deleted=false")
    List<String> selectListNames(@Param("userId") Long userId);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND list_name=#{listName} AND deleted=false ORDER BY COALESCE(due_at, due_date)")
    List<Todo> selectByList(@Param("userId") Long userId, @Param("listName") String listName);

    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND list_name=#{listName} AND completed=false AND deleted=false ORDER BY COALESCE(due_at, due_date)")
    List<Todo> selectActiveByList(@Param("userId") Long userId, @Param("listName") String listName);

    // 标签查询
    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND tags LIKE CONCAT('%', #{tag}, '%') AND deleted=false ORDER BY COALESCE(due_at, due_date)")
    List<Todo> selectByTag(@Param("userId") Long userId, @Param("tag") String tag);

    // 状态操作
    @Update("UPDATE todo SET completed=true, updated_at=NOW() WHERE id=#{id} AND user_id=#{userId}")
    int markAsCompleted(@Param("id") Long id, @Param("userId") Long userId);

    @Update("UPDATE todo SET completed=false, updated_at=NOW() WHERE id=#{id} AND user_id=#{userId}")
    int unmarkAsCompleted(@Param("id") Long id, @Param("userId") Long userId);

    // 统计
    @Select("SELECT COUNT(*) FROM todo WHERE user_id=#{userId} AND deleted=false")
    int countAll(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM todo WHERE user_id=#{userId} AND due_date = CURRENT_DATE AND completed=false AND deleted=false")
    int countToday(@Param("userId") Long userId);

    @Select("SELECT COUNT(*) FROM todo WHERE user_id=#{userId} AND due_date BETWEEN CURRENT_DATE AND CURRENT_DATE + INTERVAL 7 DAY AND completed=false AND deleted=false")
    int countNext7Days(@Param("userId") Long userId);

    // 按日期查询
    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND DATE(COALESCE(due_at, due_date))=#{date} AND deleted=false ORDER BY COALESCE(due_at, due_date), id")
    List<Todo> selectByDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    // 搜索
    @Select("SELECT * FROM todo WHERE user_id=#{userId} AND (title LIKE CONCAT('%', #{keyword}, '%') OR description LIKE CONCAT('%', #{keyword}, '%')) AND deleted=false ORDER BY COALESCE(due_at, due_date)")
    List<Todo> search(@Param("userId") Long userId, @Param("keyword") String keyword);

    @Select("SELECT estimated_minutes FROM todo WHERE user_id=#{userId} AND completed=true AND deleted=false AND estimated_minutes IS NOT NULL ORDER BY updated_at DESC LIMIT #{limit}")
    List<Integer> selectRecentCompletedEstimatedMinutes(@Param("userId") Long userId, @Param("limit") int limit);
}