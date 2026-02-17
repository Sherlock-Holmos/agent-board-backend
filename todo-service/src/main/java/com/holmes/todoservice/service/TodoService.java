package com.holmes.todoservice.service;

import com.holmes.todoservice.dto.request.TodoUpdateRequest;
import com.holmes.todoservice.dto.request.SubtaskCreateRequest;
import com.holmes.todoservice.dto.request.SubtaskUpdateRequest;
import com.holmes.todoservice.dto.request.ReminderCreateRequest;
import com.holmes.todoservice.dto.request.ReminderUpdateRequest;
import com.holmes.todoservice.dto.request.RecurrenceRuleCreateRequest;
import com.holmes.todoservice.dto.request.RecurrenceRuleUpdateRequest;
import com.holmes.todoservice.dto.request.AttachmentCreateRequest;
import com.holmes.todoservice.dto.request.AttachmentUpdateRequest;
import com.holmes.todoservice.dto.request.ActivityLogCreateRequest;
import com.holmes.todoservice.entity.Todo;
import com.holmes.todoservice.entity.Subtask;
import com.holmes.todoservice.entity.Reminder;
import com.holmes.todoservice.entity.RecurrenceRule;
import com.holmes.todoservice.entity.Attachment;
import com.holmes.todoservice.entity.ActivityLog;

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
    List<Todo> getActiveTodos(Long userId);
    List<Todo> getTodayTodos(Long userId);
    List<Todo> getNext7DaysTodos(Long userId);
    List<Todo> getInboxTodos(Long userId);
    List<Todo> getCompletedTodos(Long userId);
    List<Todo> getDeletedTodos(Long userId);
    List<Todo> getNoDateTodos(Long userId);

    // 清单
    List<String> getUserLists(Long userId);
    List<Todo> getTodosByList(Long userId, String listName);
    List<Todo> getActiveTodosByList(Long userId, String listName);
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

    // 子任务
    List<Subtask> getSubtasks(Long todoId, Long userId);
    Subtask addSubtask(Long todoId, Long userId, SubtaskCreateRequest request);
    Subtask updateSubtask(Long todoId, Long subtaskId, Long userId, SubtaskUpdateRequest request);
    void deleteSubtask(Long todoId, Long subtaskId, Long userId);

    // 提醒
    List<Reminder> getReminders(Long todoId, Long userId);
    Reminder addReminder(Long todoId, Long userId, ReminderCreateRequest request);
    Reminder updateReminder(Long todoId, Long reminderId, Long userId, ReminderUpdateRequest request);
    void deleteReminder(Long todoId, Long reminderId, Long userId);

    // 重复规则
    List<RecurrenceRule> getRecurrenceRules(Long todoId, Long userId);
    RecurrenceRule addRecurrenceRule(Long todoId, Long userId, RecurrenceRuleCreateRequest request);
    RecurrenceRule updateRecurrenceRule(Long todoId, Long ruleId, Long userId, RecurrenceRuleUpdateRequest request);
    void deleteRecurrenceRule(Long todoId, Long ruleId, Long userId);

    // 附件
    List<Attachment> getAttachments(Long todoId, Long userId);
    Attachment addAttachment(Long todoId, Long userId, AttachmentCreateRequest request);
    Attachment updateAttachment(Long todoId, Long attachmentId, Long userId, AttachmentUpdateRequest request);
    void deleteAttachment(Long todoId, Long attachmentId, Long userId);

    // 动态日志
    List<ActivityLog> getActivityLogs(Long todoId, Long userId);
    ActivityLog addActivityLog(Long todoId, Long userId, ActivityLogCreateRequest request);
}