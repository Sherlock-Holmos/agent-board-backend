package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class UserProfileUpdateRequest {
    private String timezone;
    private String workHours;
    private String chronotype;
    private String energyCurve;
    private Integer defaultTaskDuration;
    private Integer focusBlockMinutes;
}
