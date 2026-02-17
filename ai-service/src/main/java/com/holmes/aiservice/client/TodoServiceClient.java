package com.holmes.aiservice.client;

import com.holmes.aiservice.dto.ProfileSummaryUpdateRequest;
import com.holmes.aiservice.dto.TodoCreateRequest;
import com.holmes.aiservice.dto.TodoItem;
import com.holmes.aiservice.dto.TodoUpdateRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Component
public class TodoServiceClient {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public TodoServiceClient(RestTemplate restTemplate,
                             @Value("${todo.service.base-url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public TodoItem createTodo(TodoCreateRequest request, Long userId) {
        HttpEntity<TodoCreateRequest> entity = new HttpEntity<>(request, headers(userId));
        ResponseEntity<TodoItem> response = restTemplate.exchange(
                baseUrl + "/todos",
                HttpMethod.POST,
                entity,
                TodoItem.class
        );
        return response.getBody();
    }

    public TodoItem getTodoById(Long id, Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        ResponseEntity<TodoItem> response = restTemplate.exchange(
                baseUrl + "/todos/" + id,
                HttpMethod.GET,
                entity,
                TodoItem.class
        );
        return response.getBody();
    }

    public List<TodoItem> listTodos(String type, Long userId) {
        String path = switch (type == null ? "all" : type.trim().toLowerCase()) {
            case "today" -> "/todos/today";
            case "next7days", "next-7-days" -> "/todos/next-7-days";
            case "inbox" -> "/todos/inbox";
            case "completed" -> "/todos/completed";
            case "deleted" -> "/todos/deleted";
            case "nodate", "no-date" -> "/todos/no-date";
            default -> "/todos";
        };
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        ResponseEntity<List<TodoItem>> response = restTemplate.exchange(
                baseUrl + path,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

    public List<TodoItem> searchTodos(String keyword, Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/todos/search")
            .queryParam("keyword", keyword)
            .toUriString();
        ResponseEntity<List<TodoItem>> response = restTemplate.exchange(
            url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

    public TodoItem updateTodo(Long id, TodoUpdateRequest request, Long userId) {
        HttpEntity<TodoUpdateRequest> entity = new HttpEntity<>(request, headers(userId));
        ResponseEntity<TodoItem> response = restTemplate.exchange(
                baseUrl + "/todos/" + id,
                HttpMethod.PATCH,
                entity,
                TodoItem.class
        );
        return response.getBody();
    }

    public TodoItem markCompleted(Long id, Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        ResponseEntity<TodoItem> response = restTemplate.exchange(
                baseUrl + "/todos/" + id + "/complete",
                HttpMethod.POST,
                entity,
                TodoItem.class
        );
        return response.getBody();
    }

    public TodoItem unmarkCompleted(Long id, Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        ResponseEntity<TodoItem> response = restTemplate.exchange(
                baseUrl + "/todos/" + id + "/uncomplete",
                HttpMethod.POST,
                entity,
                TodoItem.class
        );
        return response.getBody();
    }

    public void deleteTodo(Long id, Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        restTemplate.exchange(
                baseUrl + "/todos/" + id,
                HttpMethod.DELETE,
                entity,
                Void.class
        );
    }

    public void moveTodoToList(Long id, String listName, Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        restTemplate.exchange(
                baseUrl + "/todos/" + id + "/move/" + listName,
                HttpMethod.POST,
                entity,
                Void.class
        );
    }

    public List<String> getLists(Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        ResponseEntity<List<String>> response = restTemplate.exchange(
                baseUrl + "/todos/lists",
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

    public List<String> getTags(Long userId) {
        HttpEntity<Void> entity = new HttpEntity<>(headers(userId));
        ResponseEntity<List<String>> response = restTemplate.exchange(
                baseUrl + "/todos/tags",
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<>() {}
        );
        return response.getBody();
    }

    public void updateRecentProfileSummary(Long userId, String summary) {
        ProfileSummaryUpdateRequest request = new ProfileSummaryUpdateRequest(summary);
        HttpEntity<ProfileSummaryUpdateRequest> entity = new HttpEntity<>(request, headers(userId));
        restTemplate.exchange(
                baseUrl + "/agent/profile/recent/summary",
                HttpMethod.PUT,
                entity,
                Void.class
        );
    }

    private HttpHeaders headers(Long userId) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-User-Id", String.valueOf(userId));
        return headers;
    }
}
