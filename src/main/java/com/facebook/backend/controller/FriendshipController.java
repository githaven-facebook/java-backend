package com.facebook.backend.controller;

import com.facebook.backend.dto.response.ApiResponse;
import com.facebook.backend.dto.response.FriendshipResponse;
import com.facebook.backend.dto.response.UserResponse;
import com.facebook.backend.service.FriendshipService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendshipController {

    private final FriendshipService friendshipService;

    @PostMapping("/request/{addresseeId}")
    public ResponseEntity<ApiResponse<FriendshipResponse>> sendFriendRequest(
            Authentication authentication,
            @PathVariable Long addresseeId) {
        Long userId = (Long) authentication.getPrincipal();
        FriendshipResponse response = friendshipService.sendFriendRequest(userId, addresseeId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Friend request sent", response));
    }

    @PutMapping("/request/{friendshipId}/accept")
    public ResponseEntity<ApiResponse<FriendshipResponse>> acceptFriendRequest(
            Authentication authentication,
            @PathVariable Long friendshipId) {
        Long userId = (Long) authentication.getPrincipal();
        FriendshipResponse response = friendshipService.respondToRequest(friendshipId, userId, true);
        return ResponseEntity.ok(ApiResponse.success("Friend request accepted", response));
    }

    @PutMapping("/request/{friendshipId}/reject")
    public ResponseEntity<ApiResponse<FriendshipResponse>> rejectFriendRequest(
            Authentication authentication,
            @PathVariable Long friendshipId) {
        Long userId = (Long) authentication.getPrincipal();
        FriendshipResponse response = friendshipService.respondToRequest(friendshipId, userId, false);
        return ResponseEntity.ok(ApiResponse.success("Friend request rejected", response));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> getFriends(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<UserResponse> friends = friendshipService.getFriends(userId);
        return ResponseEntity.ok(ApiResponse.success(friends));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<FriendshipResponse>>> getPendingRequests(
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<FriendshipResponse> requests = friendshipService.getPendingRequests(userId);
        return ResponseEntity.ok(ApiResponse.success(requests));
    }
}
