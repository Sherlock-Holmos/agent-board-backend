package com.holmes.todoservice.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.holmes.todoservice.dto.request.AgentPlanGenerateRequest;
import com.holmes.todoservice.dto.request.AvailabilitySlotRequest;
import com.holmes.todoservice.dto.request.AvailabilityUpdateRequest;
import com.holmes.todoservice.dto.request.UserFeedbackCreateRequest;
import com.holmes.todoservice.dto.request.UserProfileUpdateRequest;
import com.holmes.todoservice.dto.request.UserProfilePolicyUpdateRequest;
import com.holmes.todoservice.dto.request.UserPreferenceUpdateRequest;
import com.holmes.todoservice.dto.response.AgentPlanResponse;
import com.holmes.todoservice.entity.AgentPlan;
import com.holmes.todoservice.entity.AgentRecommendation;
import com.holmes.todoservice.entity.Todo;
import com.holmes.todoservice.entity.UserAvailability;
import com.holmes.todoservice.entity.UserFeedback;
import com.holmes.todoservice.entity.UserProfile;
import com.holmes.todoservice.entity.UserProfileBase;
import com.holmes.todoservice.entity.UserProfileRecent;
import com.holmes.todoservice.entity.UserProfilePolicy;
import com.holmes.todoservice.entity.UserPreference;
import com.holmes.todoservice.mapper.AgentPlanMapper;
import com.holmes.todoservice.mapper.AgentRecommendationMapper;
import com.holmes.todoservice.mapper.TodoMapper;
import com.holmes.todoservice.mapper.UserAvailabilityMapper;
import com.holmes.todoservice.mapper.UserFeedbackMapper;
import com.holmes.todoservice.mapper.UserProfileBaseMapper;
import com.holmes.todoservice.mapper.UserProfileRecentMapper;
import com.holmes.todoservice.mapper.UserProfilePolicyMapper;
import com.holmes.todoservice.mapper.UserPreferenceMapper;
import com.holmes.todoservice.service.AgentPlanningService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class AgentPlanningServiceImpl implements AgentPlanningService {

    private static final DateTimeFormatter ISO_TIME = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final UserProfileBaseMapper userProfileBaseMapper;
    private final UserProfileRecentMapper userProfileRecentMapper;
    private final UserProfilePolicyMapper userProfilePolicyMapper;
    private final UserPreferenceMapper userPreferenceMapper;
    private final UserAvailabilityMapper userAvailabilityMapper;
    private final AgentPlanMapper agentPlanMapper;
    private final AgentRecommendationMapper agentRecommendationMapper;
    private final UserFeedbackMapper userFeedbackMapper;
    private final TodoMapper todoMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public UserProfile getProfile(Long userId) {
        return getMergedProfile(userId);
    }

    @Override
    public UserProfile getMergedProfile(Long userId) {
        UserProfileBase base = getBaseProfile(userId);
        UserProfileRecent recent = getRecentProfile(userId);
        UserProfilePolicy policy = getPolicy(userId);
        UserProfile merged = mergeProfiles(base, recent, policy, userId);
        UserPreference preference = getPreference(userId);
        return applyPreference(merged, preference);
    }

    @Override
    public UserProfileBase getBaseProfile(Long userId) {
        return userProfileBaseMapper.selectByUserId(userId)
                .orElseGet(() -> defaultBaseProfile(userId));
    }

    @Override
    public UserProfileRecent getRecentProfile(Long userId) {
        return userProfileRecentMapper.selectByUserId(userId)
                .orElseGet(() -> defaultRecentProfile(userId));
    }

    @Override
    public UserProfilePolicy getPolicy(Long userId) {
        return userProfilePolicyMapper.selectByUserId(userId)
                .orElseGet(() -> defaultPolicy(userId));
    }

    @Override
    public UserProfileBase upsertBaseProfile(Long userId, UserProfileUpdateRequest request) {
        UserProfileBase profile = getBaseProfile(userId);
        profile.setUserId(userId);
        applyProfileUpdate(profile, request);
        profile.setCreatedAt(profile.getCreatedAt() == null ? LocalDateTime.now() : profile.getCreatedAt());
        profile.setUpdatedAt(LocalDateTime.now());
        userProfileBaseMapper.upsert(profile);
        return getBaseProfile(userId);
    }

    @Override
    public UserProfileRecent upsertRecentProfile(Long userId, UserProfileUpdateRequest request) {
        UserProfileRecent profile = getRecentProfile(userId);
        profile.setUserId(userId);
        applyProfileUpdate(profile, request);
        profile.setCreatedAt(profile.getCreatedAt() == null ? LocalDateTime.now() : profile.getCreatedAt());
        profile.setUpdatedAt(LocalDateTime.now());
        userProfileRecentMapper.upsert(profile);
        return getRecentProfile(userId);
    }

    @Override
    public UserProfileRecent updateRecentProfileSummary(Long userId, String summary) {
        UserProfileRecent profile = getRecentProfile(userId);
        profile.setUserId(userId);
        profile.setSummary(StringUtils.hasText(summary) ? summary.trim() : null);
        profile.setCreatedAt(profile.getCreatedAt() == null ? LocalDateTime.now() : profile.getCreatedAt());
        profile.setUpdatedAt(LocalDateTime.now());
        userProfileRecentMapper.upsert(profile);
        return getRecentProfile(userId);
    }

    @Override
    public UserProfilePolicy upsertPolicy(Long userId, UserProfilePolicyUpdateRequest request) {
        UserProfilePolicy policy = getPolicy(userId);
        policy.setUserId(userId);
        if (request.getBaseWeight() != null) {
            policy.setBaseWeight(clampWeight(request.getBaseWeight()));
        }
        if (request.getRecentWeight() != null) {
            policy.setRecentWeight(clampWeight(request.getRecentWeight()));
        }
        normalizePolicy(policy);
        policy.setCreatedAt(policy.getCreatedAt() == null ? LocalDateTime.now() : policy.getCreatedAt());
        policy.setUpdatedAt(LocalDateTime.now());
        userProfilePolicyMapper.upsert(policy);
        return getPolicy(userId);
    }

    @Override
    public UserPreference getPreference(Long userId) {
        return userPreferenceMapper.selectByUserId(userId)
                .orElseGet(() -> defaultPreference(userId));
    }

    @Override
    public UserPreference upsertPreference(Long userId, UserPreferenceUpdateRequest request) {
        UserPreference preference = getPreference(userId);
        preference.setUserId(userId);
        if (StringUtils.hasText(request.getTimezone())) {
            preference.setTimezone(request.getTimezone());
        }
        if (request.getWorkHours() != null) {
            preference.setWorkHours(request.getWorkHours());
        }
        if (request.getChronotype() != null) {
            preference.setChronotype(request.getChronotype());
        }
        if (request.getEnergyCurve() != null) {
            preference.setEnergyCurve(request.getEnergyCurve());
        }
        if (request.getDefaultTaskDuration() != null) {
            preference.setDefaultTaskDuration(request.getDefaultTaskDuration());
        }
        if (request.getFocusBlockMinutes() != null) {
            preference.setFocusBlockMinutes(request.getFocusBlockMinutes());
        }
        if (request.getPreferredContexts() != null) {
            preference.setPreferredContexts(request.getPreferredContexts());
        }
        preference.setCreatedAt(preference.getCreatedAt() == null ? LocalDateTime.now() : preference.getCreatedAt());
        preference.setUpdatedAt(LocalDateTime.now());
        userPreferenceMapper.upsert(preference);
        return getPreference(userId);
    }

    @Override
    public List<UserAvailability> getAvailability(Long userId) {
        return userAvailabilityMapper.selectByUserId(userId);
    }

    @Override
    public List<UserAvailability> replaceAvailability(Long userId, AvailabilityUpdateRequest request) {
        userAvailabilityMapper.deleteByUserId(userId);
        List<UserAvailability> result = new ArrayList<>();
        if (request == null || request.getSlots() == null) {
            return result;
        }
        for (AvailabilitySlotRequest slot : request.getSlots()) {
            if (slot.getDayOfWeek() == null || slot.getStartTime() == null || slot.getEndTime() == null) {
                continue;
            }
            if (slot.getEndTime().isBefore(slot.getStartTime())) {
                continue;
            }
            UserAvailability availability = new UserAvailability();
            availability.setUserId(userId);
            availability.setDayOfWeek(slot.getDayOfWeek());
            availability.setStartTime(slot.getStartTime());
            availability.setEndTime(slot.getEndTime());
            availability.setSource(StringUtils.hasText(slot.getSource()) ? slot.getSource() : "manual");
            availability.setCreatedAt(LocalDateTime.now());
            availability.setUpdatedAt(LocalDateTime.now());
            userAvailabilityMapper.insert(availability);
            result.add(availability);
        }
        return result;
    }

    @Override
    public AgentPlanResponse getPlan(Long userId, LocalDate planDate) {
        LocalDate targetDate = planDate != null ? planDate : LocalDate.now();
        Optional<AgentPlan> planOpt = agentPlanMapper.selectLatest(userId, targetDate);
        AgentPlanResponse response = new AgentPlanResponse();
        if (planOpt.isEmpty()) {
            response.setPlan(null);
            response.setRecommendations(List.of());
            return response;
        }
        AgentPlan plan = planOpt.get();
        response.setPlan(plan);
        response.setRecommendations(agentRecommendationMapper.selectByPlanId(plan.getId()));
        return response;
    }

    @Override
    public AgentPlanResponse generatePlan(Long userId, AgentPlanGenerateRequest request) {
        LocalDate planDate = request != null && request.getPlanDate() != null ? request.getPlanDate() : LocalDate.now();
        UserProfile profile = getMergedProfile(userId);
        List<UserAvailability> availability = getAvailability(userId);
        List<UserAvailability> slots = resolveSlotsForDate(availability, planDate);

        List<Todo> todos = todoMapper.selectAll(userId);
        List<Todo> candidates = new ArrayList<>();
        for (Todo todo : todos) {
            if (Boolean.TRUE.equals(todo.getCompleted())) {
                continue;
            }
            if (todo.getDueDate() != null && todo.getDueDate().isAfter(planDate)) {
                continue;
            }
            candidates.add(todo);
        }

        candidates.sort(Comparator
                .comparing((Todo todo) -> priorityScore(todo.getPriority())).reversed()
                .thenComparing(todo -> todo.getDueDate() == null ? LocalDate.MAX : todo.getDueDate())
                .thenComparing(todo -> todo.getImportanceWeight() == null ? 0.0 : todo.getImportanceWeight(), Comparator.reverseOrder()));

        List<AgentRecommendation> recommendations = new ArrayList<>();
        List<Map<String, Object>> planItems = new ArrayList<>();

        int defaultMinutes = profile.getDefaultTaskDuration() != null ? profile.getDefaultTaskDuration() : 30;
        LocalDateTime now = LocalDateTime.now();

        int slotIndex = 0;
        LocalDateTime cursor = null;
        LocalDateTime slotEnd = null;

        for (Todo todo : candidates) {
            int minutes = todo.getEstimatedMinutes() != null ? todo.getEstimatedMinutes() : defaultMinutes;
            if (cursor == null || slotEnd == null || cursor.plusMinutes(minutes).isAfter(slotEnd)) {
                if (slotIndex >= slots.size()) {
                    break;
                }
                UserAvailability slot = slots.get(slotIndex++);
                cursor = LocalDateTime.of(planDate, slot.getStartTime());
                slotEnd = LocalDateTime.of(planDate, slot.getEndTime());
                if (cursor.isBefore(now) && planDate.equals(now.toLocalDate())) {
                    cursor = now.isAfter(slotEnd) ? slotEnd : now;
                }
                if (cursor.plusMinutes(minutes).isAfter(slotEnd)) {
                    continue;
                }
            }

            LocalDateTime startAt = cursor;
            LocalDateTime endAt = cursor.plusMinutes(minutes);
            cursor = endAt;

            AgentRecommendation recommendation = new AgentRecommendation();
            recommendation.setTodoId(todo.getId());
            recommendation.setStartAt(startAt);
            recommendation.setEndAt(endAt);
            recommendation.setReason(buildReason(todo));
            recommendation.setConfidence(0.7);
            recommendation.setCreatedAt(LocalDateTime.now());
            recommendations.add(recommendation);

            Map<String, Object> item = new HashMap<>();
            item.put("todoId", todo.getId());
            item.put("title", todo.getTitle());
            item.put("startAt", ISO_TIME.format(startAt));
            item.put("endAt", ISO_TIME.format(endAt));
            planItems.add(item);
        }

        AgentPlan plan = new AgentPlan();
        plan.setUserId(userId);
        plan.setPlanDate(planDate);
        plan.setPlanJson(toJson(planItems));
        plan.setScore(scorePlan(recommendations.size(), candidates.size()));
        plan.setVersion(nextVersion(userId, planDate));
        plan.setCreatedAt(LocalDateTime.now());
        plan.setUpdatedAt(LocalDateTime.now());
        agentPlanMapper.insert(plan);

        for (AgentRecommendation recommendation : recommendations) {
            recommendation.setPlanId(plan.getId());
            agentRecommendationMapper.insert(recommendation);
        }

        AgentPlanResponse response = new AgentPlanResponse();
        response.setPlan(plan);
        response.setRecommendations(recommendations);
        return response;
    }

    @Override
    public UserFeedback addFeedback(Long userId, UserFeedbackCreateRequest request) {
        UserFeedback feedback = new UserFeedback();
        feedback.setUserId(userId);
        feedback.setTodoId(request.getTodoId());
        feedback.setPlanId(request.getPlanId());
        feedback.setAction(request.getAction());
        feedback.setReason(request.getReason());
        feedback.setRating(request.getRating());
        feedback.setCreatedAt(LocalDateTime.now());
        userFeedbackMapper.insert(feedback);
        updateRecentProfileFromSignal(userId, request.getAction(), request.getReason());
        return feedback;
    }

    @Override
    public void updateRecentProfileFromSignal(Long userId, String action, String payload) {
        Map<String, Object> data = parseSignalPayload(payload);
        if (data.isEmpty()) {
            data = parseSignalPayload(action);
        }
        if (data.isEmpty()) {
            return;
        }
        UserProfileRecent profile = getRecentProfile(userId);
        boolean changed = false;

        String timezone = getString(data, "timezone");
        if (StringUtils.hasText(timezone)) {
            profile.setTimezone(timezone);
            changed = true;
        }

        String workHours = getString(data, "workHours");
        if (StringUtils.hasText(workHours)) {
            profile.setWorkHours(workHours);
            changed = true;
        }

        String chronotype = getString(data, "chronotype");
        if (StringUtils.hasText(chronotype)) {
            profile.setChronotype(chronotype);
            changed = true;
        }

        String energyCurve = getString(data, "energyCurve");
        if (StringUtils.hasText(energyCurve)) {
            profile.setEnergyCurve(energyCurve);
            changed = true;
        }

        Integer defaultTaskDuration = getInteger(data, "defaultTaskDuration", "estimatedMinutes", "avgTaskMinutes");
        if (defaultTaskDuration != null && defaultTaskDuration > 0) {
            profile.setDefaultTaskDuration(smoothInt(profile.getDefaultTaskDuration(), defaultTaskDuration));
            changed = true;
        }

        Integer focusBlockMinutes = getInteger(data, "focusBlockMinutes", "focusBlock", "focusMinutes");
        if (focusBlockMinutes != null && focusBlockMinutes > 0) {
            profile.setFocusBlockMinutes(smoothInt(profile.getFocusBlockMinutes(), focusBlockMinutes));
            changed = true;
        }

        if (!changed) {
            return;
        }
        profile.setUserId(userId);
        profile.setCreatedAt(profile.getCreatedAt() == null ? LocalDateTime.now() : profile.getCreatedAt());
        profile.setUpdatedAt(LocalDateTime.now());
        userProfileRecentMapper.upsert(profile);
    }

    private UserProfileBase defaultBaseProfile(Long userId) {
        UserProfileBase profile = new UserProfileBase();
        profile.setUserId(userId);
        profile.setTimezone("Asia/Shanghai");
        profile.setDefaultTaskDuration(30);
        profile.setFocusBlockMinutes(60);
        profile.setCreatedAt(LocalDateTime.now());
        profile.setUpdatedAt(LocalDateTime.now());
        return profile;
    }

    private UserProfileRecent defaultRecentProfile(Long userId) {
        UserProfileRecent profile = new UserProfileRecent();
        profile.setUserId(userId);
        profile.setCreatedAt(LocalDateTime.now());
        profile.setUpdatedAt(LocalDateTime.now());
        return profile;
    }

    private UserProfilePolicy defaultPolicy(Long userId) {
        UserProfilePolicy policy = new UserProfilePolicy();
        policy.setUserId(userId);
        policy.setBaseWeight(0.7);
        policy.setRecentWeight(0.3);
        policy.setCreatedAt(LocalDateTime.now());
        policy.setUpdatedAt(LocalDateTime.now());
        return policy;
    }

    private UserPreference defaultPreference(Long userId) {
        UserPreference preference = new UserPreference();
        preference.setUserId(userId);
        preference.setCreatedAt(LocalDateTime.now());
        preference.setUpdatedAt(LocalDateTime.now());
        return preference;
    }

    private Map<String, Object> parseSignalPayload(String payload) {
        if (!StringUtils.hasText(payload)) {
            return Collections.emptyMap();
        }
        String trimmed = payload.trim();
        if (!trimmed.startsWith("{")) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> value = objectMapper.readValue(trimmed, Map.class);
            return value != null ? value : Collections.emptyMap();
        } catch (JsonProcessingException ex) {
            return Collections.emptyMap();
        }
    }

    private String getString(Map<String, Object> data, String key) {
        Object value = data.get(key);
        if (value == null) {
            return null;
        }
        String text = String.valueOf(value).trim();
        return StringUtils.hasText(text) ? text : null;
    }

    private Integer getInteger(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value == null) {
                continue;
            }
            if (value instanceof Number number) {
                return number.intValue();
            }
            String text = String.valueOf(value).trim();
            if (!StringUtils.hasText(text)) {
                continue;
            }
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException ex) {
                // ignore
            }
        }
        return null;
    }

    private Integer smoothInt(Integer existing, Integer candidate) {
        if (existing == null) {
            return candidate;
        }
        return (int) Math.round(existing * 0.7 + candidate * 0.3);
    }

    private void applyProfileUpdate(UserProfileBase profile, UserProfileUpdateRequest request) {
        if (StringUtils.hasText(request.getTimezone())) {
            profile.setTimezone(request.getTimezone());
        }
        if (request.getWorkHours() != null) {
            profile.setWorkHours(request.getWorkHours());
        }
        if (request.getChronotype() != null) {
            profile.setChronotype(request.getChronotype());
        }
        if (request.getEnergyCurve() != null) {
            profile.setEnergyCurve(request.getEnergyCurve());
        }
        if (request.getDefaultTaskDuration() != null) {
            profile.setDefaultTaskDuration(request.getDefaultTaskDuration());
        }
        if (request.getFocusBlockMinutes() != null) {
            profile.setFocusBlockMinutes(request.getFocusBlockMinutes());
        }
    }

    private void applyProfileUpdate(UserProfileRecent profile, UserProfileUpdateRequest request) {
        if (StringUtils.hasText(request.getTimezone())) {
            profile.setTimezone(request.getTimezone());
        }
        if (request.getWorkHours() != null) {
            profile.setWorkHours(request.getWorkHours());
        }
        if (request.getChronotype() != null) {
            profile.setChronotype(request.getChronotype());
        }
        if (request.getEnergyCurve() != null) {
            profile.setEnergyCurve(request.getEnergyCurve());
        }
        if (request.getDefaultTaskDuration() != null) {
            profile.setDefaultTaskDuration(request.getDefaultTaskDuration());
        }
        if (request.getFocusBlockMinutes() != null) {
            profile.setFocusBlockMinutes(request.getFocusBlockMinutes());
        }
    }

    private UserProfile mergeProfiles(UserProfileBase base, UserProfileRecent recent, UserProfilePolicy policy, Long userId) {
        double baseWeight = policy.getBaseWeight() != null ? policy.getBaseWeight() : 0.7;
        double recentWeight = policy.getRecentWeight() != null ? policy.getRecentWeight() : 0.3;
        if (baseWeight + recentWeight == 0) {
            baseWeight = 0.7;
            recentWeight = 0.3;
        }

        UserProfile merged = new UserProfile();
        merged.setUserId(userId);
        merged.setTimezone(pickString(base.getTimezone(), recent.getTimezone(), baseWeight, recentWeight, "Asia/Shanghai"));
        merged.setWorkHours(pickString(base.getWorkHours(), recent.getWorkHours(), baseWeight, recentWeight, null));
        merged.setChronotype(pickString(base.getChronotype(), recent.getChronotype(), baseWeight, recentWeight, null));
        merged.setEnergyCurve(pickString(base.getEnergyCurve(), recent.getEnergyCurve(), baseWeight, recentWeight, null));
        merged.setDefaultTaskDuration(pickNumber(base.getDefaultTaskDuration(), recent.getDefaultTaskDuration(), baseWeight, recentWeight, 30));
        merged.setFocusBlockMinutes(pickNumber(base.getFocusBlockMinutes(), recent.getFocusBlockMinutes(), baseWeight, recentWeight, 60));
        merged.setCreatedAt(LocalDateTime.now());
        merged.setUpdatedAt(LocalDateTime.now());
        return merged;
    }

    private UserProfile applyPreference(UserProfile merged, UserPreference preference) {
        if (preference == null) return merged;
        if (StringUtils.hasText(preference.getTimezone())) {
            merged.setTimezone(preference.getTimezone());
        }
        if (StringUtils.hasText(preference.getWorkHours())) {
            merged.setWorkHours(preference.getWorkHours());
        }
        if (StringUtils.hasText(preference.getChronotype())) {
            merged.setChronotype(preference.getChronotype());
        }
        if (StringUtils.hasText(preference.getEnergyCurve())) {
            merged.setEnergyCurve(preference.getEnergyCurve());
        }
        if (preference.getDefaultTaskDuration() != null) {
            merged.setDefaultTaskDuration(preference.getDefaultTaskDuration());
        }
        if (preference.getFocusBlockMinutes() != null) {
            merged.setFocusBlockMinutes(preference.getFocusBlockMinutes());
        }
        return merged;
    }

    private String pickString(String base, String recent, double baseWeight, double recentWeight, String fallback) {
        if (StringUtils.hasText(recent) && recentWeight >= baseWeight) {
            return recent;
        }
        if (StringUtils.hasText(base)) {
            return base;
        }
        return StringUtils.hasText(recent) ? recent : fallback;
    }

    private Integer pickNumber(Integer base, Integer recent, double baseWeight, double recentWeight, Integer fallback) {
        if (base == null && recent == null) return fallback;
        double baseValue = base != null ? base : fallback;
        double recentValue = recent != null ? recent : baseValue;
        double blended = (baseValue * baseWeight) + (recentValue * recentWeight);
        return (int) Math.round(blended);
    }

    private void normalizePolicy(UserProfilePolicy policy) {
        double base = policy.getBaseWeight() != null ? policy.getBaseWeight() : 0.7;
        double recent = policy.getRecentWeight() != null ? policy.getRecentWeight() : 0.3;
        double total = base + recent;
        if (total <= 0) {
            policy.setBaseWeight(0.7);
            policy.setRecentWeight(0.3);
            return;
        }
        policy.setBaseWeight(Math.round((base / total) * 100.0) / 100.0);
        policy.setRecentWeight(Math.round((recent / total) * 100.0) / 100.0);
    }

    private double clampWeight(double value) {
        if (value < 0) return 0;
        if (value > 1) return 1;
        return value;
    }

    private List<UserAvailability> resolveSlotsForDate(List<UserAvailability> availability, LocalDate planDate) {
        int dayOfWeek = planDate.getDayOfWeek().getValue() % 7;
        List<UserAvailability> slots = new ArrayList<>();
        for (UserAvailability slot : availability) {
            if (slot.getDayOfWeek() != null && slot.getDayOfWeek() == dayOfWeek) {
                slots.add(slot);
            }
        }
        if (!slots.isEmpty()) {
            slots.sort(Comparator.comparing(UserAvailability::getStartTime));
            return slots;
        }

        if (planDate.getDayOfWeek() == DayOfWeek.SATURDAY || planDate.getDayOfWeek() == DayOfWeek.SUNDAY) {
            return List.of();
        }

        UserAvailability morning = new UserAvailability();
        morning.setStartTime(LocalTime.of(9, 0));
        morning.setEndTime(LocalTime.of(12, 0));
        UserAvailability afternoon = new UserAvailability();
        afternoon.setStartTime(LocalTime.of(13, 30));
        afternoon.setEndTime(LocalTime.of(18, 0));
        return List.of(morning, afternoon);
    }

    private int priorityScore(String priority) {
        if (!StringUtils.hasText(priority)) return 1;
        return switch (priority.toUpperCase()) {
            case "P1" -> 4;
            case "P2" -> 3;
            case "P3" -> 2;
            default -> 1;
        };
    }

    private double scorePlan(int scheduled, int total) {
        if (total == 0) return 0.0;
        return Math.round((scheduled * 100.0 / total) * 100.0) / 100.0;
    }

    private int nextVersion(Long userId, LocalDate planDate) {
        return agentPlanMapper.selectLatest(userId, planDate)
                .map(plan -> plan.getVersion() != null ? plan.getVersion() + 1 : 1)
                .orElse(1);
    }

    private String buildReason(Todo todo) {
        StringBuilder reason = new StringBuilder("基于优先级与截止期安排");
        if (todo.getDueDate() != null) {
            reason.append("，截止: ").append(todo.getDueDate());
        }
        return reason.toString();
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException ex) {
            return "[]";
        }
    }
}
