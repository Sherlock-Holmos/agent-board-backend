package com.holmes.todoservice.dto.request;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RecurrenceRuleUpdateRequest {
    private String rrule;
    private String timezone;
    private LocalDateTime nextRunAt;
    private Boolean active;
}
