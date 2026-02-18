package com.holmes.aiservice.agent.tools;

import com.holmes.aiservice.client.TodoServiceClient;
import com.holmes.aiservice.dto.TodoCreateRequest;
import com.holmes.aiservice.dto.TodoItem;
import com.holmes.aiservice.dto.TodoUpdateRequest;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Component
public class TodoTools {

    private final TodoServiceClient todoServiceClient;

    public TodoTools(TodoServiceClient todoServiceClient) {
        this.todoServiceClient = todoServiceClient;
    }

    @Tool("创建待办。参数: userId, title, description, dueDate(yyyy-MM-dd), dueAt(yyyy-MM-ddTHH:mm:ss), listName, tags(逗号分隔), priority(P1|P2|P3|P4)")
    public String createTodo(Long userId,
                             String title,
                             String description,
                             String dueDate,
                             String dueAt,
                             String listName,
                             String tags,
                             String priority) {
        TodoCreateRequest request = new TodoCreateRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setListName(isBlank(listName) ? "收集箱" : listName);
        request.setTags(tags);
        request.setPriority(isBlank(priority) ? "P4" : priority);
        request.setDueDate(parseDate(dueDate));
        request.setDueAt(parseDateTime(dueAt));
        TodoItem todo = todoServiceClient.createTodo(request, userId);
        return formatTodo(todo);
    }

    @Tool("获取待办列表。type可选: all,today,next7days,inbox,completed,deleted,noDate")
    public String listTodos(Long userId, String type) {
        List<TodoItem> todos = todoServiceClient.listTodos(type, userId);
        return formatTodoList(todos);
    }

    @Tool("按关键词搜索待办。参数: userId, keyword")
    public String searchTodos(Long userId, String keyword) {
        List<TodoItem> todos = todoServiceClient.searchTodos(keyword, userId);
        return formatTodoList(todos);
    }

    @Tool("获取待办详情。参数: userId, todoId")
    public String getTodo(Long userId, Long todoId) {
        TodoItem todo = todoServiceClient.getTodoById(todoId, userId);
        return formatTodo(todo);
    }

    @Tool("更新待办字段。参数: userId, todoId, title, description, dueDate(yyyy-MM-dd), dueAt(yyyy-MM-ddTHH:mm:ss), listName, tags(逗号分隔), priority, completed")
    public String updateTodo(Long userId,
                             Long todoId,
                             String title,
                             String description,
                             String dueDate,
                             String dueAt,
                             String listName,
                             String tags,
                             String priority,
                             Boolean completed) {
        TodoUpdateRequest request = new TodoUpdateRequest();
        request.setTitle(title);
        request.setDescription(description);
        request.setListName(listName);
        request.setTags(tags);
        request.setPriority(priority);
        request.setCompleted(completed);
        request.setDueDate(parseDate(dueDate));
        request.setDueAt(parseDateTime(dueAt));
        TodoItem todo = todoServiceClient.updateTodo(todoId, request, userId);
        return formatTodo(todo);
    }

    @Tool("标记待办为完成。参数: userId, todoId")
    public String completeTodo(Long userId, Long todoId) {
        TodoItem todo = todoServiceClient.markCompleted(todoId, userId);
        return formatTodo(todo);
    }

    @Tool("取消待办完成状态。参数: userId, todoId")
    public String uncompleteTodo(Long userId, Long todoId) {
        TodoItem todo = todoServiceClient.unmarkCompleted(todoId, userId);
        return formatTodo(todo);
    }

    @Tool("删除待办。参数: userId, todoId")
    public String deleteTodo(Long userId, Long todoId) {
        try {
            todoServiceClient.deleteTodo(todoId, userId);
            return "已删除待办: " + todoId;
        } catch (RestClientException ex) {
            return "删除失败，请稍后重试。";
        }
    }

    @Tool("按标题删除待办。参数: userId, title。若匹配多个，返回候选列表供用户确认")
    public String deleteTodoByTitle(Long userId, String title) {
        if (isBlank(title)) {
            return "请提供要删除的任务标题";
        }
        List<TodoItem> todos;
        try {
            todos = todoServiceClient.searchTodos(title, userId);
        } catch (RestClientException ex) {
            return "搜索失败，请稍后重试。";
        }
        if (todos == null || todos.isEmpty()) {
            return "未找到与标题匹配的待办";
        }

        List<TodoItem> exact = todos.stream()
                .filter(t -> title.equalsIgnoreCase(nullToEmpty(t.getTitle()).trim()))
                .toList();
        List<TodoItem> candidates = exact.isEmpty() ? todos : exact;

        if (candidates.size() > 1) {
            StringBuilder builder = new StringBuilder("找到多个候选，请提供要删除的ID：\n");
            for (TodoItem item : candidates) {
                builder.append("#")
                        .append(item.getId())
                        .append(" ")
                        .append(nullToEmpty(item.getTitle()))
                        .append("\n");
            }
            return builder.toString().trim();
        }

        TodoItem target = candidates.get(0);
        try {
            todoServiceClient.deleteTodo(target.getId(), userId);
            return "已删除待办: " + target.getId();
        } catch (RestClientException ex) {
            return "删除失败，请稍后重试。";
        }
    }

    @Tool("移动待办到清单。参数: userId, todoId, listName")
    public String moveTodo(Long userId, Long todoId, String listName) {
        todoServiceClient.moveTodoToList(todoId, listName, userId);
        return "已移动待办 " + todoId + " 到清单: " + listName;
    }

    @Tool("获取所有清单名称。参数: userId")
    public String getLists(Long userId) {
        List<String> lists = todoServiceClient.getLists(userId);
        if (lists == null || lists.isEmpty()) {
            return "当前没有清单";
        }
        return "清单: " + String.join("、", lists);
    }

    @Tool("获取所有标签。参数: userId")
    public String getTags(Long userId) {
        List<String> tags = todoServiceClient.getTags(userId);
        if (tags == null || tags.isEmpty()) {
            return "当前没有标签";
        }
        return "标签: " + String.join("、", tags);
    }

    private LocalDate parseDate(String date) {
        if (isBlank(date)) {
            return null;
        }
        return LocalDate.parse(date.trim());
    }

    private LocalDateTime parseDateTime(String value) {
        if (isBlank(value)) {
            return null;
        }
        try {
            return LocalDateTime.parse(value.trim());
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String formatTodoList(List<TodoItem> todos) {
        if (todos == null || todos.isEmpty()) {
            return "暂无待办";
        }
        StringBuilder builder = new StringBuilder();
        for (TodoItem todo : todos) {
            builder.append(formatTodoLine(todo)).append("\n");
        }
        return builder.toString().trim();
    }

    private String formatTodo(TodoItem todo) {
        if (todo == null) {
            return "未找到待办";
        }
        return formatTodoLine(todo);
    }

    private String formatTodoLine(TodoItem todo) {
        String due = todo.getDueAt() != null
            ? todo.getDueAt().toString()
            : (todo.getDueDate() == null ? "无日期" : todo.getDueDate().toString());
        String listName = isBlank(todo.getListName()) ? "收集箱" : todo.getListName();
        String tags = isBlank(todo.getTags()) ? "无标签" : todo.getTags();
        String status = Boolean.TRUE.equals(todo.getCompleted()) ? "已完成" : "未完成";
        return String.format("#%d %s | %s | %s | %s | %s",
                todo.getId(),
                nullToEmpty(todo.getTitle()),
                status,
                due,
                listName,
                tags);
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
