package com.holmes.aiservice.controller;

import com.holmes.aiservice.agent.TodoAgent;
import com.holmes.aiservice.client.TodoServiceClient;
import com.holmes.aiservice.dto.AgentRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private static final Logger logger = LoggerFactory.getLogger(AgentController.class);

    private final TodoAgent todoAgent;
    private final TodoServiceClient todoServiceClient;

    public AgentController(TodoAgent todoAgent, TodoServiceClient todoServiceClient) {
        this.todoAgent = todoAgent;
        this.todoServiceClient = todoServiceClient;
    }

    @PostMapping("/execute")
    public ResponseEntity<Map<String, String>> executeAgent(@RequestBody AgentRequest request,
                                                            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        try {
            if (userId == null) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "缺少X-User-Id请求头");
                errorResponse.put("status", "error");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(errorResponse);
            }
            String query = request.getQuery() != null ? request.getQuery() : request.getMessage();
            if (query == null || query.trim().isEmpty()) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("error", "请求体必须包含query或message字段");
                errorResponse.put("status", "error");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(errorResponse);
            }
            String profile = request.getProfile();
            boolean profileProvided = profile != null && !profile.trim().isEmpty();
            boolean updateProfile = Boolean.TRUE.equals(request.getUpdateProfile());
            TodoAgent.AgentResult result = todoAgent.execute(userId, query, profile, profileProvided, updateProfile);

            Map<String, String> response = new HashMap<>();
            response.put("response", result.response());
            response.put("profile", result.profile());
            response.put("status", "success");

            if (result.profile() != null && !result.profile().trim().isEmpty()) {
                try {
                    todoServiceClient.updateRecentProfileSummary(userId, result.profile());
                } catch (Exception ex) {
                    logger.warn("Failed to persist profile summary for userId={}", userId, ex);
                }
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            errorResponse.put("status", "error");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(errorResponse);
        }
    }
}