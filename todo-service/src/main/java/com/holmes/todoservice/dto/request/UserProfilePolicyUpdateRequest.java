package com.holmes.todoservice.dto.request;

import lombok.Data;

@Data
public class UserProfilePolicyUpdateRequest {
    private Double baseWeight;
    private Double recentWeight;
}
