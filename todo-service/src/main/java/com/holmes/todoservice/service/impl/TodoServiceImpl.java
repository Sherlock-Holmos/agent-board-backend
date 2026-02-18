package com.holmes.todoservice.service.impl;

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
import com.holmes.todoservice.entity.Tag;
import com.holmes.todoservice.entity.TodoList;
import com.holmes.todoservice.entity.Subtask;
import com.holmes.todoservice.entity.Reminder;
import com.holmes.todoservice.entity.RecurrenceRule;
import com.holmes.todoservice.entity.Attachment;
import com.holmes.todoservice.entity.ActivityLog;
import com.holmes.todoservice.mapper.TagMapper;
import com.holmes.todoservice.mapper.TodoListMapper;
import com.holmes.todoservice.mapper.TodoMapper;
import com.holmes.todoservice.mapper.TodoTagMapper;
import com.holmes.todoservice.mapper.SubtaskMapper;
import com.holmes.todoservice.mapper.ReminderMapper;
import com.holmes.todoservice.mapper.RecurrenceRuleMapper;
import com.holmes.todoservice.mapper.AttachmentMapper;
import com.holmes.todoservice.mapper.ActivityLogMapper;
import com.holmes.todoservice.service.AgentPlanningService;
import com.holmes.todoservice.service.TodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class TodoServiceImpl implements TodoService {

    private static final Pattern LOG_MINUTES_PATTERN = Pattern.compile("(\\d{1,4})");

    private final TodoMapper todoMapper;
    private final TodoListMapper todoListMapper;
    private final TagMapper tagMapper;
    private final TodoTagMapper todoTagMapper;
    private final SubtaskMapper subtaskMapper;
    private final ReminderMapper reminderMapper;
    private final RecurrenceRuleMapper recurrenceRuleMapper;
    private final AttachmentMapper attachmentMapper;
    private final ActivityLogMapper activityLogMapper;
    private final AgentPlanningService agentPlanningService;

    // 基础CRUD
    @Override
    public Todo createTodo(Todo todo) {
        if (todo.getDueAt() != null && todo.getDueDate() == null) {
            todo.setDueDate(todo.getDueAt().toLocalDate());
        }
        if (todo.getEstimatedMinutes() == null) {
            Integer autoEstimate = resolveAutoEstimateMinutes(todo.getUserId());
            if (autoEstimate != null) {
                todo.setEstimatedMinutes(autoEstimate);
            }
        }
        String listName = normalizeListName(todo.getListName());
        Long listId = ensureListId(todo.getUserId(), listName);
        todo.setListName(listName);
        todo.setListId(listId);
        todo.setTags(normalizeTagsAsString(todo.getTags()));
        todo.setCreatedAt(LocalDateTime.now());
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.insert(todo);
        syncTodoTags(todo.getUserId(), todo.getId(), todo.getTags());
        return todo;
    }

    @Override
    public Todo updateTodo(Todo todo) {
        if (todo.getDueAt() != null && todo.getDueDate() == null) {
            todo.setDueDate(todo.getDueAt().toLocalDate());
        }
        String listName = normalizeListName(todo.getListName());
        Long listId = ensureListId(todo.getUserId(), listName);
        todo.setListName(listName);
        todo.setListId(listId);
        todo.setTags(normalizeTagsAsString(todo.getTags()));
        todo.setUpdatedAt(LocalDateTime.now());
        todoMapper.update(todo);
        syncTodoTags(todo.getUserId(), todo.getId(), todo.getTags());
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
    public List<Todo> getActiveTodos(Long userId) {
        return todoMapper.selectActive(userId);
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
        return todoListMapper.selectNamesByUser(userId);
    }

    @Override
    public List<Todo> getTodosByList(Long userId, String listName) {
        return todoMapper.selectByList(userId, listName);
    }

    @Override
    public List<Todo> getActiveTodosByList(Long userId, String listName) {
        return todoMapper.selectActiveByList(userId, listName);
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
        return tagMapper.selectNamesByUser(userId);
    }

    @Override
    public List<Todo> getTodosByTag(Long userId, String tag) {
        return todoMapper.selectByTag(userId, tag);
    }

    // 状态操作
    @Override
    public Todo markAsCompleted(Long id, Long userId) {
        todoMapper.markAsCompleted(id, userId);
        Todo todo = getTodoById(id, userId);
        if (todo.getEstimatedMinutes() != null) {
            String payload = "{\"defaultTaskDuration\":" + todo.getEstimatedMinutes() + "}";
            agentPlanningService.updateRecentProfileFromSignal(userId, "todo_completed", payload);
        }
        return todo;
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
        todo.setDueAt(null);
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
            String listName = normalizeListName(request.getListName());
            Long listId = ensureListId(userId, listName);
            existingTodo.setListName(listName);
            existingTodo.setListId(listId);
        }
        if (request.getTags() != null) {
            existingTodo.setTags(normalizeTagsAsString(request.getTags()));
        }
        if (request.getCompleted() != null) {
            existingTodo.setCompleted(request.getCompleted());
        }
        if (request.getPriority() != null) {
            existingTodo.setPriority(request.getPriority());
        }
        if (Boolean.TRUE.equals(request.getClearDueDate())) {
            existingTodo.setDueDate(null);
            existingTodo.setDueAt(null);
        } else if (request.getDueAt() != null) {
            existingTodo.setDueAt(request.getDueAt());
            existingTodo.setDueDate(request.getDueAt().toLocalDate());
        } else if (request.getDueDate() != null) {
            existingTodo.setDueDate(request.getDueDate());
            existingTodo.setDueAt(null);
        }
        if (request.getEstimatedMinutes() != null) {
            existingTodo.setEstimatedMinutes(request.getEstimatedMinutes());
        }
        if (request.getEffortLevel() != null) {
            existingTodo.setEffortLevel(request.getEffortLevel());
        }
        if (request.getContext() != null) {
            existingTodo.setContext(request.getContext());
        }
        if (request.getLocation() != null) {
            existingTodo.setLocation(request.getLocation());
        }
        if (request.getEnergyRequired() != null) {
            existingTodo.setEnergyRequired(request.getEnergyRequired());
        }
        if (request.getDeadlineStrict() != null) {
            existingTodo.setDeadlineStrict(request.getDeadlineStrict());
        }
        if (request.getImportanceWeight() != null) {
            existingTodo.setImportanceWeight(request.getImportanceWeight());
        }

        if (!StringUtils.hasText(existingTodo.getListName())) {
            String listName = normalizeListName(existingTodo.getListName());
            Long listId = ensureListId(userId, listName);
            existingTodo.setListName(listName);
            existingTodo.setListId(listId);
        } else if (existingTodo.getListId() == null) {
            existingTodo.setListId(ensureListId(userId, existingTodo.getListName()));
        }

        // 设置更新时间
        existingTodo.setUpdatedAt(LocalDateTime.now());

        // 保存更新
        todoMapper.update(existingTodo);

        // 同步标签关联
        syncTodoTags(userId, existingTodo.getId(), existingTodo.getTags());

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

    @Override
    public List<Subtask> getSubtasks(Long todoId, Long userId) {
        getTodoById(todoId, userId);
        return subtaskMapper.selectByTodoId(todoId);
    }

    @Override
    public Subtask addSubtask(Long todoId, Long userId, SubtaskCreateRequest request) {
        getTodoById(todoId, userId);
        Subtask subtask = new Subtask();
        subtask.setTodoId(todoId);
        subtask.setTitle(request.getTitle());
        subtask.setCompleted(request.getCompleted() != null ? request.getCompleted() : false);
        subtask.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        subtask.setCreatedAt(LocalDateTime.now());
        subtask.setUpdatedAt(LocalDateTime.now());
        subtask.setDeleted(false);
        subtaskMapper.insert(subtask);
        return subtask;
    }

    @Override
    public Subtask updateSubtask(Long todoId, Long subtaskId, Long userId, SubtaskUpdateRequest request) {
        getTodoById(todoId, userId);
        Subtask existing = subtaskMapper.selectById(subtaskId, todoId)
                .orElseThrow(() -> new RuntimeException("子任务不存在"));
        if (request.getTitle() != null) {
            existing.setTitle(request.getTitle());
        }
        if (request.getCompleted() != null) {
            existing.setCompleted(request.getCompleted());
        }
        if (request.getSortOrder() != null) {
            existing.setSortOrder(request.getSortOrder());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        subtaskMapper.update(existing);
        return existing;
    }

    @Override
    public void deleteSubtask(Long todoId, Long subtaskId, Long userId) {
        getTodoById(todoId, userId);
        subtaskMapper.softDelete(subtaskId, todoId);
    }

    @Override
    public List<Reminder> getReminders(Long todoId, Long userId) {
        getTodoById(todoId, userId);
        return reminderMapper.selectByTodoId(todoId);
    }

    @Override
    public Reminder addReminder(Long todoId, Long userId, ReminderCreateRequest request) {
        getTodoById(todoId, userId);
        Reminder reminder = new Reminder();
        reminder.setTodoId(todoId);
        reminder.setRemindAt(request.getRemindAt());
        reminder.setChannel(StringUtils.hasText(request.getChannel()) ? request.getChannel() : "app");
        reminder.setStatus(StringUtils.hasText(request.getStatus()) ? request.getStatus() : "pending");
        reminder.setCreatedAt(LocalDateTime.now());
        reminder.setUpdatedAt(LocalDateTime.now());
        reminderMapper.insert(reminder);
        return reminder;
    }

    @Override
    public Reminder updateReminder(Long todoId, Long reminderId, Long userId, ReminderUpdateRequest request) {
        getTodoById(todoId, userId);
        Reminder existing = reminderMapper.selectById(reminderId, todoId)
                .orElseThrow(() -> new RuntimeException("提醒不存在"));
        if (request.getRemindAt() != null) {
            existing.setRemindAt(request.getRemindAt());
        }
        if (request.getChannel() != null) {
            existing.setChannel(request.getChannel());
        }
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        reminderMapper.update(existing);
        return existing;
    }

    @Override
    public void deleteReminder(Long todoId, Long reminderId, Long userId) {
        getTodoById(todoId, userId);
        reminderMapper.delete(reminderId, todoId);
    }

    @Override
    public List<RecurrenceRule> getRecurrenceRules(Long todoId, Long userId) {
        getTodoById(todoId, userId);
        return recurrenceRuleMapper.selectByTodoId(todoId);
    }

    @Override
    public RecurrenceRule addRecurrenceRule(Long todoId, Long userId, RecurrenceRuleCreateRequest request) {
        getTodoById(todoId, userId);
        RecurrenceRule rule = new RecurrenceRule();
        rule.setTodoId(todoId);
        rule.setRrule(request.getRrule());
        rule.setTimezone(StringUtils.hasText(request.getTimezone()) ? request.getTimezone() : "Asia/Shanghai");
        rule.setNextRunAt(request.getNextRunAt());
        rule.setActive(request.getActive() != null ? request.getActive() : true);
        rule.setCreatedAt(LocalDateTime.now());
        rule.setUpdatedAt(LocalDateTime.now());
        recurrenceRuleMapper.insert(rule);
        return rule;
    }

    @Override
    public RecurrenceRule updateRecurrenceRule(Long todoId, Long ruleId, Long userId, RecurrenceRuleUpdateRequest request) {
        getTodoById(todoId, userId);
        RecurrenceRule existing = recurrenceRuleMapper.selectById(ruleId, todoId)
                .orElseThrow(() -> new RuntimeException("重复规则不存在"));
        if (request.getRrule() != null) {
            existing.setRrule(request.getRrule());
        }
        if (request.getTimezone() != null) {
            existing.setTimezone(request.getTimezone());
        }
        if (request.getNextRunAt() != null) {
            existing.setNextRunAt(request.getNextRunAt());
        }
        if (request.getActive() != null) {
            existing.setActive(request.getActive());
        }
        existing.setUpdatedAt(LocalDateTime.now());
        recurrenceRuleMapper.update(existing);
        return existing;
    }

    @Override
    public void deleteRecurrenceRule(Long todoId, Long ruleId, Long userId) {
        getTodoById(todoId, userId);
        recurrenceRuleMapper.delete(ruleId, todoId);
    }

    @Override
    public List<Attachment> getAttachments(Long todoId, Long userId) {
        getTodoById(todoId, userId);
        return attachmentMapper.selectByTodoId(todoId);
    }

    @Override
    public Attachment addAttachment(Long todoId, Long userId, AttachmentCreateRequest request) {
        getTodoById(todoId, userId);
        Attachment attachment = new Attachment();
        attachment.setTodoId(todoId);
        attachment.setFilename(request.getFilename());
        attachment.setUrl(request.getUrl());
        attachment.setMimeType(request.getMimeType());
        attachment.setSizeBytes(request.getSizeBytes());
        attachment.setCreatedAt(LocalDateTime.now());
        attachmentMapper.insert(attachment);
        return attachment;
    }

    @Override
    public Attachment updateAttachment(Long todoId, Long attachmentId, Long userId, AttachmentUpdateRequest request) {
        getTodoById(todoId, userId);
        Attachment existing = attachmentMapper.selectById(attachmentId, todoId)
                .orElseThrow(() -> new RuntimeException("附件不存在"));
        if (request.getFilename() != null) {
            existing.setFilename(request.getFilename());
        }
        if (request.getUrl() != null) {
            existing.setUrl(request.getUrl());
        }
        if (request.getMimeType() != null) {
            existing.setMimeType(request.getMimeType());
        }
        if (request.getSizeBytes() != null) {
            existing.setSizeBytes(request.getSizeBytes());
        }
        attachmentMapper.update(existing);
        return existing;
    }

    @Override
    public void deleteAttachment(Long todoId, Long attachmentId, Long userId) {
        getTodoById(todoId, userId);
        attachmentMapper.delete(attachmentId, todoId);
    }

    @Override
    public List<ActivityLog> getActivityLogs(Long todoId, Long userId) {
        getTodoById(todoId, userId);
        return activityLogMapper.selectByTodoId(todoId);
    }

    @Override
    public ActivityLog addActivityLog(Long todoId, Long userId, ActivityLogCreateRequest request) {
        getTodoById(todoId, userId);
        ActivityLog log = new ActivityLog();
        log.setTodoId(todoId);
        log.setUserId(userId);
        log.setAction(request.getAction());
        log.setPayload(toJsonPayload(request.getPayload()));
        log.setCreatedAt(LocalDateTime.now());
        activityLogMapper.insert(log);
        agentPlanningService.updateRecentProfileFromSignal(userId, request.getAction(), request.getPayload());
        return log;
    }

    private Integer resolveAutoEstimateMinutes(Long userId) {
        List<Integer> samples = new ArrayList<>();

        List<Integer> completedEstimates = todoMapper.selectRecentCompletedEstimatedMinutes(userId, 20);
        if (completedEstimates != null) {
            completedEstimates.stream()
                .filter(Objects::nonNull)
                .filter(value -> value > 0)
                .forEach(samples::add);
        }

        List<ActivityLog> logs = activityLogMapper.selectRecentByUser(userId, 30);
        if (logs != null) {
            for (ActivityLog log : logs) {
                Integer minutes = extractMinutesFromLog(log);
                if (minutes != null && minutes > 0) {
                    samples.add(minutes);
                }
            }
        }

        if (!samples.isEmpty()) {
            return averageMinutes(samples);
        }

        try {
            Integer fallback = agentPlanningService.getMergedProfile(userId).getDefaultTaskDuration();
            return fallback != null && fallback > 0 ? fallback : null;
        } catch (Exception ex) {
            return null;
        }
    }

    private Integer extractMinutesFromLog(ActivityLog log) {
        if (log == null || !StringUtils.hasText(log.getPayload())) {
            return null;
        }
        String payload = log.getPayload();
        String lower = payload.toLowerCase(Locale.ROOT);
        if (!payload.contains("分钟") && !lower.contains("min")) {
            return null;
        }
        Matcher matcher = LOG_MINUTES_PATTERN.matcher(payload);
        if (!matcher.find()) {
            return null;
        }
        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private Integer averageMinutes(List<Integer> samples) {
        if (samples == null || samples.isEmpty()) {
            return null;
        }
        int sum = 0;
        int count = 0;
        for (Integer value : samples) {
            if (value == null) continue;
            sum += value;
            count += 1;
        }
        if (count == 0) return null;
        return Math.max(1, Math.round((float) sum / count));
    }

    private String toJsonPayload(String payload) {
        if (!StringUtils.hasText(payload)) {
            return null;
        }
        String trimmed = payload.trim();
        if (trimmed.startsWith("{") || trimmed.startsWith("[") || trimmed.startsWith("\"")
                || "true".equalsIgnoreCase(trimmed) || "false".equalsIgnoreCase(trimmed)
                || "null".equalsIgnoreCase(trimmed) || trimmed.matches("-?\\d+(\\.\\d+)?")) {
            return trimmed;
        }
        String escaped = trimmed.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + escaped + "\"";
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

    private String normalizeListName(String listName) {
        if (!StringUtils.hasText(listName)) {
            return "收集箱";
        }
        return listName.trim();
    }

    private Long ensureListId(Long userId, String listName) {
        return todoListMapper.findByUserAndName(userId, listName)
                .map(TodoList::getId)
                .orElseGet(() -> {
                    TodoList list = new TodoList();
                    list.setUserId(userId);
                    list.setName(listName);
                    list.setSortOrder(0);
                    list.setCreatedAt(LocalDateTime.now());
                    list.setUpdatedAt(LocalDateTime.now());
                    list.setDeleted(false);
                    todoListMapper.insert(list);
                    return list.getId();
                });
    }

    private String normalizeTagsAsString(String tags) {
        List<String> normalized = normalizeTags(tags);
        if (normalized.isEmpty()) {
            return null;
        }
        return String.join(",", normalized);
    }

    private List<String> normalizeTags(String tags) {
        if (!StringUtils.hasText(tags)) {
            return List.of();
        }
        String[] parts = tags.split(",");
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        for (String part : parts) {
            if (!StringUtils.hasText(part)) {
                continue;
            }
            unique.add(part.trim());
        }
        return new ArrayList<>(unique);
    }

    private void syncTodoTags(Long userId, Long todoId, String tags) {
        List<String> names = normalizeTags(tags);
        todoTagMapper.deleteByTodoId(todoId);
        if (names.isEmpty()) {
            return;
        }
        for (String name : names) {
            if (tagMapper.findByUserAndName(userId, name).isEmpty()) {
                Tag tag = new Tag();
                tag.setUserId(userId);
                tag.setName(name);
                tag.setCreatedAt(LocalDateTime.now());
                tag.setUpdatedAt(LocalDateTime.now());
                tag.setDeleted(false);
                tagMapper.insert(tag);
            }
        }
        List<Tag> tagsInDb = tagMapper.selectByUserAndNames(userId, names);
        List<Long> tagIds = tagsInDb.stream().map(Tag::getId).toList();
        if (!tagIds.isEmpty()) {
            todoTagMapper.insertBatch(todoId, tagIds);
        }
    }
}