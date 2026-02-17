package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityLog {
    private Long id;
    private Long todoId;
    private Long userId;
    private String action;
    private String payload;
    private LocalDateTime createdAt;
}
