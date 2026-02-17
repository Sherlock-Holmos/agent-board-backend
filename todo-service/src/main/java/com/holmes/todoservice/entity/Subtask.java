package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Subtask {
    private Long id;
    private Long todoId;
    private String title;
    private Boolean completed;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
}
