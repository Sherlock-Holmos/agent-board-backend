package com.holmes.todoservice.dto.response;

import com.holmes.todoservice.entity.AgentPlan;
import com.holmes.todoservice.entity.AgentRecommendation;
import lombok.Data;

import java.util.List;

@Data
public class AgentPlanResponse {
    private AgentPlan plan;
    private List<AgentRecommendation> recommendations;
}
