package com.facebook.backend.controller;

import com.facebook.backend.dto.response.ApiResponse;
import com.facebook.backend.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    public ResponseEntity<ApiResponse<Boolean>> toggleLike(
            Authentication authentication,
            @PathVariable Long postId) {
        Long userId = (Long) authentication.getPrincipal();
        boolean liked = likeService.toggleLike(postId, userId);
        String message = liked ? "Post liked" : "Post unliked";
        return ResponseEntity.ok(ApiResponse.success(message, liked));
    }
}
