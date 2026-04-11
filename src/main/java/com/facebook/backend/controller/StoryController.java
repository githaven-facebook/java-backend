package com.facebook.backend.controller;

import com.facebook.backend.dto.request.CreateStoryRequest;
import com.facebook.backend.dto.response.ApiResponse;
import com.facebook.backend.dto.response.StoryResponse;
import com.facebook.backend.service.FriendshipService;
import com.facebook.backend.service.StoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stories")
@RequiredArgsConstructor
public class StoryController {

    private final StoryService storyService;
    private final FriendshipService friendshipService;

    @PostMapping
    public ResponseEntity<ApiResponse<StoryResponse>> createStory(
            Authentication authentication,
            @RequestBody CreateStoryRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        StoryResponse response = storyService.createStory(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Story created", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<StoryResponse>>> getMyStories(
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<StoryResponse> stories = storyService.getActiveStories(userId);
        return ResponseEntity.ok(ApiResponse.success(stories));
    }

    @GetMapping("/feed")
    public ResponseEntity<ApiResponse<List<StoryResponse>>> getStoryFeed(
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<Long> friendIds = friendshipService.getFriendIds(userId);
        List<StoryResponse> stories = storyService.getStoryFeed(userId, friendIds);
        return ResponseEntity.ok(ApiResponse.success(stories));
    }

    @DeleteMapping("/{storyId}")
    public ResponseEntity<ApiResponse<Void>> deleteStory(
            Authentication authentication,
            @PathVariable Long storyId) {
        Long userId = (Long) authentication.getPrincipal();
        storyService.deleteStory(storyId, userId);
        return ResponseEntity.ok(ApiResponse.success("Story deleted", null));
    }
}
