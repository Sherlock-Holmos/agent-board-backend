package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class Todo {
    private Long id;
    private Long userId;
    private Long listId;

    // 基础信息
    private String title;
    private String description;

    // 清单与组织（简化：用字符串）
    private String listName = "收集箱";  // 清单名称
    private String tags;               // 标签，逗号分隔

    // 状态
    private Boolean completed = false;  // 是否完成
    private String priority = "P4"; // 优先级 (P1/P2/P3/P4)

    // Agent 规划属性
    private Integer estimatedMinutes;
    private String effortLevel;
    private String context;
    private String location;
    private String energyRequired;
    private Boolean deadlineStrict = false;
    private Double importanceWeight = 0.0;

    // 时间
    private LocalDate dueDate;          // 截止日期
    private LocalDateTime dueAt;        // 截止时间
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
    private Boolean deleted = false;    // 软删除

    // 业务方法
    public boolean isToday() {
        return dueDate != null && dueDate.equals(LocalDate.now());
    }

    public boolean isOverdue() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && !completed;
    }
}