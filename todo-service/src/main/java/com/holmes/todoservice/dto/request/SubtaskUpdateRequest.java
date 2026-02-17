package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class SubtaskUpdateRequest {
    private String title;
    private Boolean completed;
    private Integer sortOrder;
}
