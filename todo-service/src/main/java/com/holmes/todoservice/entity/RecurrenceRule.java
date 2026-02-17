package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecurrenceRule {
    private Long id;
    private Long todoId;
    private String rrule;
    private String timezone;
    private LocalDateTime nextRunAt;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
