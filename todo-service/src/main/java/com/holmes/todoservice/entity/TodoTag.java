package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TodoTag {
    private Long todoId;
    private Long tagId;
    private LocalDateTime createdAt;
}
