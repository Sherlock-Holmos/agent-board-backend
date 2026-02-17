package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AgentPlan {
    private Long id;
    private Long userId;
    private LocalDate planDate;
    private String planJson;
    private Double score;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
