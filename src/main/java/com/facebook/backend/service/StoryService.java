package com.facebook.backend.service;

import com.facebook.backend.dto.request.CreateStoryRequest;
import com.facebook.backend.dto.response.StoryResponse;
import com.facebook.backend.entity.Story;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.StoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StoryService {

    private final StoryRepository storyRepository;
    private final UserService userService;

    @Transactional
    public StoryResponse createStory(Long userId, CreateStoryRequest request) {
        if (request.getContent() == null && request.getImageUrl() == null) {
            throw new BadRequestException("Story must have at least content or an image");
        }

        User author = userService.findUserById(userId);

        Story story = Story.builder()
                .author(author)
                .content(request.getContent())
                .imageUrl(request.getImageUrl())
                .expiresAt(LocalDateTime.now().plusHours(24))
                .build();

        story = storyRepository.save(story);
        return StoryResponse.from(story);
    }

    public List<StoryResponse> getActiveStories(Long userId) {
        return storyRepository.findActiveByAuthorId(userId, LocalDateTime.now())
                .stream()
                .map(StoryResponse::from)
                .collect(Collectors.toList());
    }

    public List<StoryResponse> getStoryFeed(Long userId, List<Long> friendIds) {
        List<Long> authorIds = new ArrayList<>(friendIds);
        authorIds.add(userId);
        return storyRepository.findActiveFeedStories(authorIds, LocalDateTime.now())
                .stream()
                .map(StoryResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteStory(Long storyId, Long userId) {
        Story story = storyRepository.findById(storyId)
                .orElseThrow(() -> new ResourceNotFoundException("Story not found with id: " + storyId));

        if (!story.getAuthor().getId().equals(userId)) {
            throw new BadRequestException("You can only delete your own stories");
        }

        storyRepository.delete(story);
    }

    @Transactional
    public void cleanupExpiredStories() {
        storyRepository.deleteExpired(LocalDateTime.now());
    }
}
