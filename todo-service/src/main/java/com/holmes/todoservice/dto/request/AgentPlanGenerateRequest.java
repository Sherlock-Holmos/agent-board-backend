package com.holmes.todoservice.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class AgentPlanGenerateRequest {
    private LocalDate planDate;
}
