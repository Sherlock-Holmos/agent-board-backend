package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class SubtaskCreateRequest {
    private String title;
    private Boolean completed;
    private Integer sortOrder;
}
