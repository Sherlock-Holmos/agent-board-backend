package com.holmes.todoservice.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Attachment {
    private Long id;
    private Long todoId;
    private String filename;
    private String url;
    private String mimeType;
    private Long sizeBytes;
    private LocalDateTime createdAt;
}
