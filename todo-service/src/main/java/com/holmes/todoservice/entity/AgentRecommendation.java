package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AgentRecommendation {
    private Long id;
    private Long planId;
    private Long todoId;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private String reason;
    private Double confidence;
    private LocalDateTime createdAt;
}
