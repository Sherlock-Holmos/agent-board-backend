package com.holmes.todoservice.service;

import com.holmes.todoservice.dto.request.AgentPlanGenerateRequest;
import com.holmes.todoservice.dto.request.AvailabilityUpdateRequest;
import com.holmes.todoservice.dto.request.UserFeedbackCreateRequest;
import com.holmes.todoservice.dto.request.UserProfileUpdateRequest;
import com.holmes.todoservice.dto.request.UserProfilePolicyUpdateRequest;
import com.holmes.todoservice.dto.request.UserPreferenceUpdateRequest;
import com.holmes.todoservice.dto.response.AgentPlanResponse;
import com.holmes.todoservice.entity.UserAvailability;
import com.holmes.todoservice.entity.UserFeedback;
import com.holmes.todoservice.entity.UserProfile;
import com.holmes.todoservice.entity.UserProfileBase;
import com.holmes.todoservice.entity.UserProfileRecent;
import com.holmes.todoservice.entity.UserProfilePolicy;
import com.holmes.todoservice.entity.UserPreference;

import java.time.LocalDate;
import java.util.List;

public interface AgentPlanningService {
    UserProfile getProfile(Long userId);
    UserProfile getMergedProfile(Long userId);
    UserProfileBase getBaseProfile(Long userId);
    UserProfileRecent getRecentProfile(Long userId);
    UserProfilePolicy getPolicy(Long userId);
    UserProfileBase upsertBaseProfile(Long userId, UserProfileUpdateRequest request);
    UserProfileRecent upsertRecentProfile(Long userId, UserProfileUpdateRequest request);
    UserProfilePolicy upsertPolicy(Long userId, UserProfilePolicyUpdateRequest request);
    UserProfileRecent updateRecentProfileSummary(Long userId, String summary);

    UserPreference getPreference(Long userId);
    UserPreference upsertPreference(Long userId, UserPreferenceUpdateRequest request);

    List<UserAvailability> getAvailability(Long userId);
    List<UserAvailability> replaceAvailability(Long userId, AvailabilityUpdateRequest request);

    AgentPlanResponse getPlan(Long userId, LocalDate planDate);
    AgentPlanResponse generatePlan(Long userId, AgentPlanGenerateRequest request);

    UserFeedback addFeedback(Long userId, UserFeedbackCreateRequest request);

    void updateRecentProfileFromSignal(Long userId, String action, String payload);
}
