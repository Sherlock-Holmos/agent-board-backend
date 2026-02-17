package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserFeedback {
    private Long id;
    private Long userId;
    private Long todoId;
    private Long planId;
    private String action;
    private String reason;
    private Integer rating;
    private LocalDateTime createdAt;
}
