package com.holmes.todoservice.service;

import com.holmes.todoservice.dto.request.TodoUpdateRequest;
import com.holmes.todoservice.entity.Todo;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TodoService {
    // 基础CRUD
    Todo createTodo(Todo todo);
    Todo updateTodo(Todo todo);
    void deleteTodo(Long id, Long userId);
    Todo getTodoById(Long id, Long userId);

    // 智能视图
    List<Todo> getAllTodos(Long userId);
    List<Todo> getTodayTodos(Long userId);
    List<Todo> getNext7DaysTodos(Long userId);
    List<Todo> getInboxTodos(Long userId);
    List<Todo> getCompletedTodos(Long userId);
    List<Todo> getDeletedTodos(Long userId);
    List<Todo> getNoDateTodos(Long userId);

    // 清单
    List<String> getUserLists(Long userId);
    List<Todo> getTodosByList(Long userId, String listName);
    void moveTodoToList(Long todoId, Long userId, String targetListName);

    // 标签
    List<String> getUserTags(Long userId);
    List<Todo> getTodosByTag(Long userId, String tag);

    // 状态
    Todo markAsCompleted(Long id, Long userId);
    Todo unmarkAsCompleted(Long id, Long userId);

    // 搜索
    List<Todo> searchTodos(Long userId, String keyword);

    // 日期
    List<Todo> getTodosByDate(Long userId, LocalDate date);
    Todo setTodoNoDate(Long id, Long userId);

    // 统计与视图
    Map<String, Object> getStatistics(Long userId);
    Map<String, Object> getTodoView(Long userId);

    /**
     * 部分更新待办事项
     * 只更新传入的字段，其他字段保持不变
     */
    Todo partialUpdateTodo(Long id, Long userId, TodoUpdateRequest request);

    /**
     * 恢复已删除的待办事项
     */
    void restoreTodo(Long id, Long userId);

    /**
     * 彻底删除待办事项
     */
    void hardDeleteTodo(Long id, Long userId);
}