package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfileRecent {
    private Long id;
    private Long userId;
    private String timezone;
    private String workHours;
    private String chronotype;
    private String energyCurve;
    private Integer defaultTaskDuration;
    private Integer focusBlockMinutes;
    private String summary;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
