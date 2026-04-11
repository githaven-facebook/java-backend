package com.facebook.backend.service;

import com.facebook.backend.dto.request.SendMessageRequest;
import com.facebook.backend.dto.response.ConversationResponse;
import com.facebook.backend.dto.response.MessageResponse;
import com.facebook.backend.entity.Conversation;
import com.facebook.backend.entity.Message;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.repository.ConversationRepository;
import com.facebook.backend.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class MessageService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    public Conversation getOrCreateConversation(Long userId, Long otherUserId) {
        return conversationRepository.findByParticipants(userId, otherUserId)
                .orElseGet(() -> {
                    User user = userService.findUserById(userId);
                    User other = userService.findUserById(otherUserId);
                    Conversation conversation = Conversation.builder()
                            .participantOne(user)
                            .participantTwo(other)
                            .build();
                    return conversationRepository.save(conversation);
                });
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getUserConversations(Long userId) {
        User currentUser = userService.findUserById(userId);
        return conversationRepository.findUserConversations(userId).stream()
                .map(conversation -> {
                    long unreadCount = messageRepository
                            .countByConversationIdAndSenderIdNotAndReadAtIsNull(conversation.getId(), userId);
                    return ConversationResponse.from(conversation, currentUser, unreadCount);
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> getMessages(Long conversationId, Long userId, Pageable pageable) {
        Conversation conversation = findConversationById(conversationId);
        verifyParticipant(conversation, userId);
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(conversationId, pageable)
                .map(MessageResponse::from);
    }

    public MessageResponse sendMessage(Long conversationId, Long senderId, SendMessageRequest request) {
        Conversation conversation = findConversationById(conversationId);
        verifyParticipant(conversation, senderId);

        User sender = userService.findUserById(senderId);

        Message message = Message.builder()
                .conversation(conversation)
                .sender(sender)
                .content(request.getContent())
                .build();

        message = messageRepository.save(message);

        conversation.setLastMessageAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        MessageResponse response = MessageResponse.from(message);

        Long recipientId = conversation.getParticipantOne().getId().equals(senderId)
                ? conversation.getParticipantTwo().getId()
                : conversation.getParticipantOne().getId();

        messagingTemplate.convertAndSendToUser(
                recipientId.toString(),
                "/queue/messages",
                response
        );

        return response;
    }

    public void markConversationRead(Long conversationId, Long userId) {
        Conversation conversation = findConversationById(conversationId);
        verifyParticipant(conversation, userId);

        List<Message> unreadMessages = messageRepository
                .findByConversationIdOrderByCreatedAtAsc(conversationId, Pageable.unpaged())
                .stream()
                .filter(m -> !m.getSender().getId().equals(userId) && m.getReadAt() == null)
                .collect(Collectors.toList());

        LocalDateTime now = LocalDateTime.now();
        unreadMessages.forEach(m -> m.setReadAt(now));
        messageRepository.saveAll(unreadMessages);
    }

    private Conversation findConversationById(Long conversationId) {
        return conversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException("Conversation not found with id: " + conversationId));
    }

    private void verifyParticipant(Conversation conversation, Long userId) {
        boolean isParticipant = conversation.getParticipantOne().getId().equals(userId)
                || conversation.getParticipantTwo().getId().equals(userId);
        if (!isParticipant) {
            throw new BadRequestException("You are not a participant in this conversation");
        }
    }
}
