package com.facebook.backend.config;

import com.facebook.backend.service.StoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StoryCleanupScheduler {

    private final StoryService storyService;

    @Scheduled(fixedRate = 3600000)
    public void cleanupExpiredStories() {
        storyService.cleanupExpiredStories();
    }
}
