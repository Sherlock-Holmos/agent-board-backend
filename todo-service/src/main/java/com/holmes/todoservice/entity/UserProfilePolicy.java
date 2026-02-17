package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserProfilePolicy {
    private Long id;
    private Long userId;
    private Double baseWeight;
    private Double recentWeight;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
