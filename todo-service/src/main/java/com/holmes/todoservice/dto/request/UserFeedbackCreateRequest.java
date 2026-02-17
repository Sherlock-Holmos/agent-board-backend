package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class UserFeedbackCreateRequest {
    private Long todoId;
    private Long planId;
    private String action;
    private String reason;
    private Integer rating;
}
