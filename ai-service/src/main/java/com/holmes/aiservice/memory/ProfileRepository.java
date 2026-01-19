package com.holmes.aiservice.memory;

public interface ProfileRepository {
    UserProfile getOrCreate(Long userId);
    void save(UserProfile profile);
}
