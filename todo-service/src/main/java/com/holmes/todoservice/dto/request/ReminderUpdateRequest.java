package com.holmes.todoservice.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ReminderUpdateRequest {
    private LocalDateTime remindAt;
    private String channel;
    private String status;
}
