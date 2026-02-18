package com.holmes.todoservice.dto.request;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TodoUpdateRequest {
    // 可选的更新字段
    private String title;
    private String description;
    private String listName;
    private String tags;
    private Boolean completed;
    private String priority;
    private LocalDate dueDate;
    private LocalDateTime dueAt;
    private Boolean clearDueDate;
    private Integer estimatedMinutes;
    private String effortLevel;
    private String context;
    private String location;
    private String energyRequired;
    private Boolean deadlineStrict;
    private Double importanceWeight;

    // 验证是否有更新字段
    public boolean hasUpdates() {
        return title != null || description != null || listName != null ||
            tags != null || completed != null || priority != null ||
            dueDate != null || dueAt != null || clearDueDate != null || estimatedMinutes != null || effortLevel != null ||
            context != null || location != null || energyRequired != null ||
            deadlineStrict != null || importanceWeight != null;
    }
}