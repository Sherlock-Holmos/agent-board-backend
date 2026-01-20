package com.holmes.todoservice.service.impl;

import com.holmes.todoservice.dto.request.TodoUpdateRequest;
import com.holmes.todoservice.entity.Todo;
import com.holmes.todoservice.mapper.TodoMapper;
import com.holmes.todoservice.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoServiceImpl implements TodoService {

    private final TodoMapper todoMapper;

    // 基础CRUD
    @Override
    public Todo createTodo(Todo todo) {
        if (!StringUtils.hasText(todo.getListName())) {
            todo.setListName("收集箱");
        }
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.insert(todo);
        return todo;
    }

    @Override
    public Todo updateTodo(Todo todo) {
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.update(todo);
        return todo;
    }

    @Override
    public void deleteTodo(Long id, Long userId) {
        todoMapper.softDelete(id, userId);
    }

    @Override
    public Todo getTodoById(Long id, Long userId) {
        return todoMapper.selectById(id, userId)
                .orElseThrow(() -> new RuntimeException("任务不存在"));
    }

    // 智能视图（对应截图左侧导航）
    @Override
    public List<Todo> getAllTodos(Long userId) {
        return todoMapper.selectAll(userId);
    }

    @Override
    public List<Todo> getTodayTodos(Long userId) {
        return todoMapper.selectToday(userId);
    }

    @Override
    public List<Todo> getNext7DaysTodos(Long userId) {
        return todoMapper.selectNext7Days(userId);
    }

    @Override
    public List<Todo> getInboxTodos(Long userId) {
        return todoMapper.selectInbox(userId);
    }

    @Override
    public List<Todo> getCompletedTodos(Long userId) {
        return todoMapper.selectCompleted(userId);
    }

    @Override
    public List<Todo> getDeletedTodos(Long userId) {
        return todoMapper.selectDeleted(userId);
    }

    @Override
    public List<Todo> getNoDateTodos(Long userId) {
        return todoMapper.selectNoDate(userId);
    }

    // 清单操作
    @Override
    public List<String> getUserLists(Long userId) {
        return todoMapper.selectListNames(userId);
    }

    @Override
    public List<Todo> getTodosByList(Long userId, String listName) {
        return todoMapper.selectByList(userId, listName);
    }

    @Override
    public void moveTodoToList(Long todoId, Long userId, String targetListName) {
        Todo todo = getTodoById(todoId, userId);
        todo.setListName(targetListName);
        updateTodo(todo);
    }

    // 标签操作
    @Override
    public List<String> getUserTags(Long userId) {
        List<Todo> todos = getAllTodos(userId);
        return todos.stream()
                .filter(t -> StringUtils.hasText(t.getTags()))
                .flatMap(t -> Arrays.stream(t.getTags().split(",")))
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public List<Todo> getTodosByTag(Long userId, String tag) {
        return todoMapper.selectByTag(userId, tag);
    }

    // 状态操作
    @Override
    public Todo markAsCompleted(Long id, Long userId) {
        todoMapper.markAsCompleted(id, userId);
        return getTodoById(id, userId);
    }

    @Override
    public Todo unmarkAsCompleted(Long id, Long userId) {
        todoMapper.unmarkAsCompleted(id, userId);
        return getTodoById(id, userId);
    }

    // 搜索
    @Override
    public List<Todo> searchTodos(Long userId, String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return getAllTodos(userId);
        }
        try {
            return todoMapper.search(userId, keyword);
        } catch (Exception ex) {
            String needle = keyword.trim().toLowerCase();
            return getAllTodos(userId).stream()
                    .filter(todo -> {
                        String title = todo.getTitle() == null ? "" : todo.getTitle();
                        String description = todo.getDescription() == null ? "" : todo.getDescription();
                        return title.toLowerCase().contains(needle)
                                || description.toLowerCase().contains(needle);
                    })
                    .collect(Collectors.toList());
        }
    }

    // 日期操作
    @Override
    public List<Todo> getTodosByDate(Long userId, LocalDate date) {
        return todoMapper.selectByDate(userId, date);
    }

    @Override
    public Todo setTodoNoDate(Long id, Long userId) {
        Todo todo = getTodoById(id, userId);
        todo.setDueDate(null);
        return updateTodo(todo);
    }

    @Override
    public Todo partialUpdateTodo(Long id, Long userId, TodoUpdateRequest request) {
        if (!request.hasUpdates()) {
            throw new RuntimeException("没有提供更新字段");
        }

        // 获取现有待办
        Todo existingTodo = getTodoById(id, userId);

        // 只更新传入的字段
        if (request.getTitle() != null) {
            existingTodo.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            existingTodo.setDescription(request.getDescription());
        }
        if (request.getListName() != null) {
            existingTodo.setListName(request.getListName());
        }
        if (request.getTags() != null) {
            existingTodo.setTags(request.getTags());
        }
        if (request.getCompleted() != null) {
            existingTodo.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            existingTodo.setPriority(request.getPriority());
        }
        if (request.getDueDate() != null) {
            existingTodo.setDueDate(request.getDueDate());
        }

        // 设置更新时间
        existingTodo.setUpdatedAt(LocalDateTime.now());

        // 保存更新
        todoMapper.update(existingTodo);

        return existingTodo;
    }

    @Override
    public void restoreTodo(Long id, Long userId) {
        // 检查待办是否存在且已删除
        Todo todo = todoMapper.selectById(id, userId)
                .orElseThrow(() -> new RuntimeException("任务不存在"));

        if (!todo.getDeleted()) {
            throw new RuntimeException("任务未被删除，无法恢复");
        }

        // 恢复待办
        todoMapper.restore(id, userId);
    }

    @Override
    public void hardDeleteTodo(Long id, Long userId) {
        todoMapper.hardDelete(id, userId);
    }

    // 统计
    @Override
    public Map<String, Object> getStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("all", todoMapper.countAll(userId));
        stats.put("today", todoMapper.countToday(userId));
        stats.put("next7Days", todoMapper.countNext7Days(userId));
        stats.put("inbox", getInboxTodos(userId).size());
        stats.put("completed", getCompletedTodos(userId).size());
        return stats;
    }

    // 视图数据
    @Override
    public Map<String, Object> getTodoView(Long userId) {
        Map<String, Object> view = new HashMap<>();

        // 统计信息
        view.put("statistics", getStatistics(userId));

        // 按日期分组的任务
        List<Todo> todos = getAllTodos(userId);
        Map<LocalDate, List<Todo>> groupedByDate = todos.stream()
                .filter(t -> t.getDueDate() != null && !t.getCompleted())
                .sorted(Comparator.comparing(Todo::getDueDate))
                .collect(Collectors.groupingBy(Todo::getDueDate, LinkedHashMap::new, Collectors.toList()));

        view.put("dateGroups", groupedByDate);

        // 清单列表
        view.put("lists", getUserLists(userId));

        // 标签列表
        view.put("tags", getUserTags(userId));

        return view;
    }
}