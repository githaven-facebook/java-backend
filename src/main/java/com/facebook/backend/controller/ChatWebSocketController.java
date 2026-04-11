package com.facebook.backend.controller;

import com.facebook.backend.dto.request.SendMessageRequest;
import com.facebook.backend.dto.response.MessageResponse;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.service.MessageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload @Valid SendMessageRequest request,
            @Header("conversationId") Long conversationId,
            Principal principal) {
        if (principal == null) {
            throw new BadRequestException("Unauthenticated WebSocket connection");
        }
        Long senderId = Long.parseLong(principal.getName());
        messageService.sendMessage(conversationId, senderId, request);
    }
}
