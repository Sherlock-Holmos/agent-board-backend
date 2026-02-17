package com.holmes.todoservice.controller;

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
import com.holmes.todoservice.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/todos")
@RequiredArgsConstructor
public class TodoController {
    private final TodoService todoService;

    // 创建待办
    @PostMapping
    public ResponseEntity<Todo> createTodo(@RequestBody Todo todo, @RequestHeader("X-User-Id") Long userId) {
        todo.setUserId(userId);
        Todo savedTodo = todoService.createTodo(todo);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedTodo);
    }

    // 获取待办详情
    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTodoById(@PathVariable("id") Long id, @RequestHeader("X-User-Id") Long userId) {
        Todo todo = todoService.getTodoById(id, userId);
        return ResponseEntity.ok(todo);
    }

    // 编辑待办信息 - 更新整个对象
    @PutMapping("/{id}")
    public ResponseEntity<Todo> updateTodo(@PathVariable("id") Long id,
                                           @RequestBody Todo todo,
                                           @RequestHeader("X-User-Id") Long userId) {
        todo.setId(id);
        todo.setUserId(userId);
        Todo updatedTodo = todoService.updateTodo(todo);
        return ResponseEntity.ok(updatedTodo);
    }

    // 部分更新待办 - 只更新特定字段（推荐）
    @PatchMapping("/{id}")
    public ResponseEntity<Todo> partialUpdateTodo(@PathVariable("id") Long id,
                                                  @RequestBody TodoUpdateRequest request,
                                                  @RequestHeader("X-User-Id") Long userId) {
        Todo updatedTodo = todoService.partialUpdateTodo(id, userId, request);
        return ResponseEntity.ok(updatedTodo);
    }

    // 删除待办（软删除）
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable("id") Long id, @RequestHeader("X-User-Id") Long userId) {
        todoService.deleteTodo(id, userId);
        return ResponseEntity.noContent().build();
    }

    // 恢复已删除的待办
    @PostMapping("/{id}/restore")
    public ResponseEntity<Void> restoreTodo(@PathVariable("id") Long id, @RequestHeader("X-User-Id") Long userId) {
        todoService.restoreTodo(id, userId);
        return ResponseEntity.ok().build();
    }

    // 彻底删除待办
    @DeleteMapping("/{id}/hard-delete")
    public ResponseEntity<Void> hardDeleteTodo(@PathVariable("id") Long id, @RequestHeader("X-User-Id") Long userId) {
        todoService.hardDeleteTodo(id, userId);
        return ResponseEntity.noContent().build();
    }

    // 获取所有待办
    @GetMapping
    public ResponseEntity<List<Todo>> getAllTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getAllTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取未完成待办
    @GetMapping("/active")
    public ResponseEntity<List<Todo>> getActiveTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getActiveTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取今日待办
    @GetMapping("/today")
    public ResponseEntity<List<Todo>> getTodayTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getTodayTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取未来7天待办
    @GetMapping("/next-7-days")
    public ResponseEntity<List<Todo>> getNext7DaysTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getNext7DaysTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取收集箱待办
    @GetMapping("/inbox")
    public ResponseEntity<List<Todo>> getInboxTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getInboxTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取已完成待办
    @GetMapping("/completed")
    public ResponseEntity<List<Todo>> getCompletedTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getCompletedTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取已删除待办
    @GetMapping("/deleted")
    public ResponseEntity<List<Todo>> getDeletedTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getDeletedTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 获取无日期待办
    @GetMapping("/no-date")
    public ResponseEntity<List<Todo>> getNoDateTodos(@RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getNoDateTodos(userId);
        return ResponseEntity.ok(todos);
    }

    // 按清单获取待办
    @GetMapping("/list/{listName}")
    public ResponseEntity<List<Todo>> getTodosByList(@PathVariable("listName") String listName,
                                                     @RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getTodosByList(userId, listName);
        return ResponseEntity.ok(todos);
    }

    // 按清单获取未完成待办
    @GetMapping("/list/{listName}/active")
    public ResponseEntity<List<Todo>> getActiveTodosByList(@PathVariable("listName") String listName,
                                                           @RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getActiveTodosByList(userId, listName);
        return ResponseEntity.ok(todos);
    }

    // 按标签获取待办
    @GetMapping("/tag/{tag}")
    public ResponseEntity<List<Todo>> getTodosByTag(@PathVariable("tag") String tag,
                                                    @RequestHeader("X-User-Id") Long userId) {
        List<Todo> todos = todoService.getTodosByTag(userId, tag);
        return ResponseEntity.ok(todos);
    }

    // 搜索待办
    @GetMapping("/search")
    public ResponseEntity<List<Todo>> searchTodos(@RequestParam("keyword") String keyword,
                                                  @RequestHeader("X-User-Id") Long userId) {
        try {
            List<Todo> todos = todoService.searchTodos(userId, keyword);
            return ResponseEntity.ok(todos);
        } catch (Exception ex) {
            List<Todo> todos = todoService.getAllTodos(userId);
            String needle = keyword == null ? "" : keyword.trim().toLowerCase();
            List<Todo> filtered = todos.stream()
                    .filter(todo -> {
                        String title = todo.getTitle() == null ? "" : todo.getTitle();
                        String description = todo.getDescription() == null ? "" : todo.getDescription();
                        return title.toLowerCase().contains(needle)
                                || description.toLowerCase().contains(needle);
                    })
                    .toList();
            return ResponseEntity.ok(filtered);
        }
    }

    // 获取用户所有清单
    @GetMapping("/lists")
    public ResponseEntity<List<String>> getUserLists(@RequestHeader("X-User-Id") Long userId) {
        List<String> lists = todoService.getUserLists(userId);
        return ResponseEntity.ok(lists);
    }

    // 获取用户所有标签
    @GetMapping("/tags")
    public ResponseEntity<List<String>> getUserTags(@RequestHeader("X-User-Id") Long userId) {
        List<String> tags = todoService.getUserTags(userId);
        return ResponseEntity.ok(tags);
    }

    // ============ 特殊操作接口 ============

    // 标记为完成
    @PostMapping("/{id}/complete")
    public ResponseEntity<Todo> markAsCompleted(@PathVariable("id") Long id,
                                                @RequestHeader("X-User-Id") Long userId) {
        Todo todo = todoService.markAsCompleted(id, userId);
        return ResponseEntity.ok(todo);
    }

    // 取消完成
    @PostMapping("/{id}/uncomplete")
    public ResponseEntity<Todo> unmarkAsCompleted(@PathVariable("id") Long id,
                                                  @RequestHeader("X-User-Id") Long userId) {
        Todo todo = todoService.unmarkAsCompleted(id, userId);
        return ResponseEntity.ok(todo);
    }

    // 设置无日期
    @PostMapping("/{id}/no-date")
    public ResponseEntity<Todo> setTodoNoDate(@PathVariable("id") Long id,
                                              @RequestHeader("X-User-Id") Long userId) {
        Todo todo = todoService.setTodoNoDate(id, userId);
        return ResponseEntity.ok(todo);
    }

    // 移动任务到清单
    @PostMapping("/{id}/move/{listName}")
    public ResponseEntity<Void> moveTodoToList(@PathVariable("id") Long id,
                                               @PathVariable String listName,
                                               @RequestHeader("X-User-Id") Long userId) {
        todoService.moveTodoToList(id, userId, listName);
        return ResponseEntity.ok().build();
    }

    // 按日期获取待办
    @GetMapping("/date/{date}")
    public ResponseEntity<List<Todo>> getTodosByDate(@PathVariable("date") String date,
                                                     @RequestHeader("X-User-Id") Long userId) {
        LocalDate localDate = LocalDate.parse(date);
        List<Todo> todos = todoService.getTodosByDate(userId, localDate);
        return ResponseEntity.ok(todos);
    }

    // 获取统计信息
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> stats = todoService.getStatistics(userId);
        return ResponseEntity.ok(stats);
    }

    // 获取视图数据（按日期分组）
    @GetMapping("/view")
    public ResponseEntity<Map<String, Object>> getTodoView(@RequestHeader("X-User-Id") Long userId) {
        Map<String, Object> view = todoService.getTodoView(userId);
        return ResponseEntity.ok(view);
    }

    // 子任务
    @GetMapping("/{id}/subtasks")
    public ResponseEntity<List<Subtask>> getSubtasks(@PathVariable("id") Long id,
                                                     @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.getSubtasks(id, userId));
    }

    @PostMapping("/{id}/subtasks")
    public ResponseEntity<Subtask> addSubtask(@PathVariable("id") Long id,
                                              @RequestBody SubtaskCreateRequest request,
                                              @RequestHeader("X-User-Id") Long userId) {
        Subtask subtask = todoService.addSubtask(id, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(subtask);
    }

    @PatchMapping("/{id}/subtasks/{subtaskId}")
    public ResponseEntity<Subtask> updateSubtask(@PathVariable("id") Long id,
                                                 @PathVariable("subtaskId") Long subtaskId,
                                                 @RequestBody SubtaskUpdateRequest request,
                                                 @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.updateSubtask(id, subtaskId, userId, request));
    }

    @DeleteMapping("/{id}/subtasks/{subtaskId}")
    public ResponseEntity<Void> deleteSubtask(@PathVariable("id") Long id,
                                              @PathVariable("subtaskId") Long subtaskId,
                                              @RequestHeader("X-User-Id") Long userId) {
        todoService.deleteSubtask(id, subtaskId, userId);
        return ResponseEntity.noContent().build();
    }

    // 提醒
    @GetMapping("/{id}/reminders")
    public ResponseEntity<List<Reminder>> getReminders(@PathVariable("id") Long id,
                                                       @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.getReminders(id, userId));
    }

    @PostMapping("/{id}/reminders")
    public ResponseEntity<Reminder> addReminder(@PathVariable("id") Long id,
                                                @RequestBody ReminderCreateRequest request,
                                                @RequestHeader("X-User-Id") Long userId) {
        Reminder reminder = todoService.addReminder(id, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(reminder);
    }

    @PatchMapping("/{id}/reminders/{reminderId}")
    public ResponseEntity<Reminder> updateReminder(@PathVariable("id") Long id,
                                                   @PathVariable("reminderId") Long reminderId,
                                                   @RequestBody ReminderUpdateRequest request,
                                                   @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.updateReminder(id, reminderId, userId, request));
    }

    @DeleteMapping("/{id}/reminders/{reminderId}")
    public ResponseEntity<Void> deleteReminder(@PathVariable("id") Long id,
                                               @PathVariable("reminderId") Long reminderId,
                                               @RequestHeader("X-User-Id") Long userId) {
        todoService.deleteReminder(id, reminderId, userId);
        return ResponseEntity.noContent().build();
    }

    // 重复规则
    @GetMapping("/{id}/recurrence-rules")
    public ResponseEntity<List<RecurrenceRule>> getRecurrenceRules(@PathVariable("id") Long id,
                                                                   @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.getRecurrenceRules(id, userId));
    }

    @PostMapping("/{id}/recurrence-rules")
    public ResponseEntity<RecurrenceRule> addRecurrenceRule(@PathVariable("id") Long id,
                                                            @RequestBody RecurrenceRuleCreateRequest request,
                                                            @RequestHeader("X-User-Id") Long userId) {
        RecurrenceRule rule = todoService.addRecurrenceRule(id, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rule);
    }

    @PatchMapping("/{id}/recurrence-rules/{ruleId}")
    public ResponseEntity<RecurrenceRule> updateRecurrenceRule(@PathVariable("id") Long id,
                                                               @PathVariable("ruleId") Long ruleId,
                                                               @RequestBody RecurrenceRuleUpdateRequest request,
                                                               @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.updateRecurrenceRule(id, ruleId, userId, request));
    }

    @DeleteMapping("/{id}/recurrence-rules/{ruleId}")
    public ResponseEntity<Void> deleteRecurrenceRule(@PathVariable("id") Long id,
                                                     @PathVariable("ruleId") Long ruleId,
                                                     @RequestHeader("X-User-Id") Long userId) {
        todoService.deleteRecurrenceRule(id, ruleId, userId);
        return ResponseEntity.noContent().build();
    }

    // 附件
    @GetMapping("/{id}/attachments")
    public ResponseEntity<List<Attachment>> getAttachments(@PathVariable("id") Long id,
                                                           @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.getAttachments(id, userId));
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<Attachment> addAttachment(@PathVariable("id") Long id,
                                                    @RequestBody AttachmentCreateRequest request,
                                                    @RequestHeader("X-User-Id") Long userId) {
        Attachment attachment = todoService.addAttachment(id, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(attachment);
    }

    @PatchMapping("/{id}/attachments/{attachmentId}")
    public ResponseEntity<Attachment> updateAttachment(@PathVariable("id") Long id,
                                                       @PathVariable("attachmentId") Long attachmentId,
                                                       @RequestBody AttachmentUpdateRequest request,
                                                       @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.updateAttachment(id, attachmentId, userId, request));
    }

    @DeleteMapping("/{id}/attachments/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(@PathVariable("id") Long id,
                                                 @PathVariable("attachmentId") Long attachmentId,
                                                 @RequestHeader("X-User-Id") Long userId) {
        todoService.deleteAttachment(id, attachmentId, userId);
        return ResponseEntity.noContent().build();
    }

    // 动态日志
    @GetMapping("/{id}/activity-logs")
    public ResponseEntity<List<ActivityLog>> getActivityLogs(@PathVariable("id") Long id,
                                                             @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(todoService.getActivityLogs(id, userId));
    }

    @PostMapping("/{id}/activity-logs")
    public ResponseEntity<ActivityLog> addActivityLog(@PathVariable("id") Long id,
                                                      @RequestBody ActivityLogCreateRequest request,
                                                      @RequestHeader("X-User-Id") Long userId) {
        ActivityLog log = todoService.addActivityLog(id, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(log);
    }
}