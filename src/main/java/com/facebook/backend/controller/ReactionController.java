package com.facebook.backend.controller;

import com.facebook.backend.dto.request.ReactRequest;
import com.facebook.backend.dto.response.ApiResponse;
import com.facebook.backend.dto.response.ReactionSummaryResponse;
import com.facebook.backend.service.ReactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts/{postId}/reactions")
@RequiredArgsConstructor
public class ReactionController {

    private final ReactionService reactionService;

    @PostMapping
    public ResponseEntity<ApiResponse<ReactionSummaryResponse>> react(
            Authentication authentication,
            @PathVariable Long postId,
            @Valid @RequestBody ReactRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        ReactionSummaryResponse summary = reactionService.react(postId, userId, request.getType());
        return ResponseEntity.ok(ApiResponse.success("Reaction updated", summary));
    }

    @DeleteMapping
    public ResponseEntity<ApiResponse<Void>> removeReaction(
            Authentication authentication,
            @PathVariable Long postId) {
        Long userId = (Long) authentication.getPrincipal();
        reactionService.removeReaction(postId, userId);
        return ResponseEntity.ok(ApiResponse.success("Reaction removed", null));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ReactionSummaryResponse>> getReactionSummary(
            Authentication authentication,
            @PathVariable Long postId) {
        Long userId = (Long) authentication.getPrincipal();
        ReactionSummaryResponse summary = reactionService.getReactionSummary(postId, userId);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }
}
