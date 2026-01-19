package com.holmes.aiservice.memory;

import org.springframework.stereotype.Service;

@Service
public class ProfileService {

    private final ProfileRepository repository;
    private final ProfileUpdater profileUpdater;

    public ProfileService(ProfileRepository repository, ProfileUpdater profileUpdater) {
        this.repository = repository;
        this.profileUpdater = profileUpdater;
    }

    public String getSummary(Long userId) {
        UserProfile profile = repository.getOrCreate(userId);
        return profile.getSummary();
    }

    public String updateSummary(String currentSummary, String userMessage, String assistantMessage) {
        String updated = profileUpdater.updateProfile(currentSummary, userMessage, assistantMessage);
        String cleaned = sanitizeSummary(updated);
        return cleaned == null || cleaned.trim().isEmpty() ? currentSummary : cleaned.trim();
    }

    public void saveSummary(Long userId, String summary) {
        if (summary == null || summary.trim().isEmpty()) {
            return;
        }
        UserProfile profile = repository.getOrCreate(userId);
        profile.setSummary(sanitizeSummary(summary));
        repository.save(profile);
    }

    public void updateFromDialogue(Long userId, String userMessage, String assistantMessage) {
        UserProfile profile = repository.getOrCreate(userId);
        String updated = profileUpdater.updateProfile(profile.getSummary(), userMessage, assistantMessage);
        String cleaned = sanitizeSummary(updated);
        if (cleaned != null && !cleaned.trim().isEmpty()) {
            profile.setSummary(cleaned.trim());
            repository.save(profile);
        }
    }

    private String sanitizeSummary(String summary) {
        if (summary == null) {
            return null;
        }
        String cleaned = summary.replaceAll("(?i)用户\s*ID[:：]?\s*\\d+", "")
                .replaceAll("(?i)user\s*id[:：]?\s*\\d+", "")
                .trim();
        return cleaned;
    }
}
