package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class ActivityLogCreateRequest {
    private String action;
    private String payload;
}
