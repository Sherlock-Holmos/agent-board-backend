package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Reminder {
    private Long id;
    private Long todoId;
    private LocalDateTime remindAt;
    private String channel;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
