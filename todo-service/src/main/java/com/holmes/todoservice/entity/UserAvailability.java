package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
public class UserAvailability {
    private Long id;
    private Long userId;
    private Integer dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String source;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
