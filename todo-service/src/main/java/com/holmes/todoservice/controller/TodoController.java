package com.holmes.todoservice.controller;

import com.holmes.todoservice.dto.request.TodoUpdateRequest;
import com.holmes.todoservice.entity.Todo;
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
}