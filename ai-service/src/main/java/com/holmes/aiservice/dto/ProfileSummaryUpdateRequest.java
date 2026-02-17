package com.holmes.aiservice.dto;

public class ProfileSummaryUpdateRequest {
    private String summary;

    public ProfileSummaryUpdateRequest() {
    }

    public ProfileSummaryUpdateRequest(String summary) {
        this.summary = summary;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
