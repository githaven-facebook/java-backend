package com.facebook.backend.controller;

import com.facebook.backend.dto.request.SendMessageRequest;
import com.facebook.backend.dto.response.ApiResponse;
import com.facebook.backend.dto.response.ConversationResponse;
import com.facebook.backend.dto.response.MessageResponse;
import com.facebook.backend.entity.Conversation;
import com.facebook.backend.service.MessageService;
import com.facebook.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/conversations")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ConversationResponse>>> getUserConversations(
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        List<ConversationResponse> conversations = messageService.getUserConversations(userId);
        return ResponseEntity.ok(ApiResponse.success(conversations));
    }

    @PostMapping("/{otherUserId}")
    public ResponseEntity<ApiResponse<ConversationResponse>> getOrCreateConversation(
            Authentication authentication,
            @PathVariable Long otherUserId) {
        Long userId = (Long) authentication.getPrincipal();
        Conversation conversation = messageService.getOrCreateConversation(userId, otherUserId);
        long unreadCount = 0;
        ConversationResponse response = ConversationResponse.from(
                conversation,
                userService.findUserById(userId),
                unreadCount
        );
        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success(response));
    }

    @GetMapping("/{conversationId}/messages")
    public ResponseEntity<ApiResponse<Page<MessageResponse>>> getMessages(
            Authentication authentication,
            @PathVariable Long conversationId,
            @PageableDefault(size = 20) Pageable pageable) {
        Long userId = (Long) authentication.getPrincipal();
        Page<MessageResponse> messages = messageService.getMessages(conversationId, userId, pageable);
        return ResponseEntity.ok(ApiResponse.success(messages));
    }

    @PostMapping("/{conversationId}/messages")
    public ResponseEntity<ApiResponse<MessageResponse>> sendMessage(
            Authentication authentication,
            @PathVariable Long conversationId,
            @Valid @RequestBody SendMessageRequest request) {
        Long userId = (Long) authentication.getPrincipal();
        MessageResponse response = messageService.sendMessage(conversationId, userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Message sent", response));
    }

    @PutMapping("/{conversationId}/read")
    public ResponseEntity<ApiResponse<Void>> markConversationRead(
            Authentication authentication,
            @PathVariable Long conversationId) {
        Long userId = (Long) authentication.getPrincipal();
        messageService.markConversationRead(conversationId, userId);
        return ResponseEntity.ok(ApiResponse.success("Conversation marked as read", null));
    }
}
