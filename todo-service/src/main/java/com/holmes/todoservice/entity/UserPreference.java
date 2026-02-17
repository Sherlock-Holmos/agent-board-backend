package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserPreference {
    private Long id;
    private Long userId;
    private String timezone;
    private String workHours;
    private String chronotype;
    private String energyCurve;
    private Integer defaultTaskDuration;
    private Integer focusBlockMinutes;
    private String preferredContexts;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
