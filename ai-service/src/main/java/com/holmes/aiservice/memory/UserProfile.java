package com.holmes.aiservice.memory;

import java.time.LocalDateTime;

public class UserProfile {
    private Long userId;
    private String summary;
    private LocalDateTime updatedAt;

    public UserProfile(Long userId) {
        this.userId = userId;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getUserId() {
        return userId;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
