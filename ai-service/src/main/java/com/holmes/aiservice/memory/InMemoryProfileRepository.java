package com.holmes.aiservice.memory;

import org.springframework.stereotype.Repository;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Repository
public class InMemoryProfileRepository implements ProfileRepository {

    private final ConcurrentMap<Long, UserProfile> store = new ConcurrentHashMap<>();

    @Override
    public UserProfile getOrCreate(Long userId) {
        return store.computeIfAbsent(userId, UserProfile::new);
    }

    @Override
    public void save(UserProfile profile) {
        store.put(profile.getUserId(), profile);
    }
}
