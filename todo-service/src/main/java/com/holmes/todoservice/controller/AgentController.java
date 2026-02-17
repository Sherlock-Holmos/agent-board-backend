package com.holmes.todoservice.controller;

import com.holmes.todoservice.dto.request.AgentPlanGenerateRequest;
import com.holmes.todoservice.dto.request.AvailabilityUpdateRequest;
import com.holmes.todoservice.dto.request.UserFeedbackCreateRequest;
import com.holmes.todoservice.dto.request.UserProfilePolicyUpdateRequest;
import com.holmes.todoservice.dto.request.UserPreferenceUpdateRequest;
import com.holmes.todoservice.dto.request.UserProfileUpdateRequest;
import com.holmes.todoservice.dto.request.UserProfileSummaryUpdateRequest;
import com.holmes.todoservice.dto.response.AgentPlanResponse;
import com.holmes.todoservice.entity.UserAvailability;
import com.holmes.todoservice.entity.UserFeedback;
import com.holmes.todoservice.entity.UserProfile;
import com.holmes.todoservice.entity.UserProfileBase;
import com.holmes.todoservice.entity.UserProfileRecent;
import com.holmes.todoservice.entity.UserProfilePolicy;
import com.holmes.todoservice.entity.UserPreference;
import com.holmes.todoservice.service.AgentPlanningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
public class AgentController {
    private final AgentPlanningService agentPlanningService;

    @GetMapping("/profile")
    public ResponseEntity<UserProfile> getProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(agentPlanningService.getMergedProfile(userId));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfile> updateProfile(@RequestHeader("X-User-Id") Long userId,
                                                     @RequestBody UserProfileUpdateRequest request) {
        agentPlanningService.upsertPreference(userId, toPreferenceRequest(request));
        return ResponseEntity.ok(agentPlanningService.getMergedProfile(userId));
    }

    @GetMapping("/profile/base")
    public ResponseEntity<UserProfileBase> getBaseProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(agentPlanningService.getBaseProfile(userId));
    }

    @PutMapping("/profile/base")
    public ResponseEntity<UserProfileBase> updateBaseProfile(@RequestHeader("X-User-Id") Long userId,
                                                             @RequestBody UserProfileUpdateRequest request) {
        return ResponseEntity.ok(agentPlanningService.upsertBaseProfile(userId, request));
    }

    @GetMapping("/profile/recent")
    public ResponseEntity<UserProfileRecent> getRecentProfile(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(agentPlanningService.getRecentProfile(userId));
    }

    @PutMapping("/profile/recent")
    public ResponseEntity<UserProfileRecent> updateRecentProfile(@RequestHeader("X-User-Id") Long userId,
                                                                 @RequestBody UserProfileUpdateRequest request) {
        return ResponseEntity.ok(agentPlanningService.upsertRecentProfile(userId, request));
    }

    @PutMapping("/profile/recent/summary")
    public ResponseEntity<UserProfileRecent> updateRecentProfileSummary(@RequestHeader("X-User-Id") Long userId,
                                                                        @RequestBody UserProfileSummaryUpdateRequest request) {
        return ResponseEntity.ok(agentPlanningService.updateRecentProfileSummary(userId, request.getSummary()));
    }

    @GetMapping("/profile/policy")
    public ResponseEntity<UserProfilePolicy> getPolicy(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(agentPlanningService.getPolicy(userId));
    }

    @PutMapping("/profile/policy")
    public ResponseEntity<UserProfilePolicy> updatePolicy(@RequestHeader("X-User-Id") Long userId,
                                                          @RequestBody UserProfilePolicyUpdateRequest request) {
        return ResponseEntity.ok(agentPlanningService.upsertPolicy(userId, request));
    }

    @GetMapping("/preference")
    public ResponseEntity<UserPreference> getPreference(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(agentPlanningService.getPreference(userId));
    }

    @PutMapping("/preference")
    public ResponseEntity<UserPreference> updatePreference(@RequestHeader("X-User-Id") Long userId,
                                                           @RequestBody UserPreferenceUpdateRequest request) {
        return ResponseEntity.ok(agentPlanningService.upsertPreference(userId, request));
    }

    private UserPreferenceUpdateRequest toPreferenceRequest(UserProfileUpdateRequest request) {
        UserPreferenceUpdateRequest pref = new UserPreferenceUpdateRequest();
        pref.setTimezone(request.getTimezone());
        pref.setWorkHours(request.getWorkHours());
        pref.setChronotype(request.getChronotype());
        pref.setEnergyCurve(request.getEnergyCurve());
        pref.setDefaultTaskDuration(request.getDefaultTaskDuration());
        pref.setFocusBlockMinutes(request.getFocusBlockMinutes());
        return pref;
    }

    @GetMapping("/availability")
    public ResponseEntity<List<UserAvailability>> getAvailability(@RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(agentPlanningService.getAvailability(userId));
    }

    @PutMapping("/availability")
    public ResponseEntity<List<UserAvailability>> updateAvailability(@RequestHeader("X-User-Id") Long userId,
                                                                     @RequestBody AvailabilityUpdateRequest request) {
        return ResponseEntity.ok(agentPlanningService.replaceAvailability(userId, request));
    }

    @GetMapping("/plan")
    public ResponseEntity<AgentPlanResponse> getPlan(@RequestHeader("X-User-Id") Long userId,
                                                     @RequestParam(value = "date", required = false) String date) {
        LocalDate planDate = date != null ? LocalDate.parse(date) : null;
        return ResponseEntity.ok(agentPlanningService.getPlan(userId, planDate));
    }

    @PostMapping("/plan")
    public ResponseEntity<AgentPlanResponse> generatePlan(@RequestHeader("X-User-Id") Long userId,
                                                          @RequestBody(required = false) AgentPlanGenerateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agentPlanningService.generatePlan(userId, request));
    }

    @PostMapping("/feedback")
    public ResponseEntity<UserFeedback> addFeedback(@RequestHeader("X-User-Id") Long userId,
                                                    @RequestBody UserFeedbackCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(agentPlanningService.addFeedback(userId, request));
    }
}
