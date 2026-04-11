package com.facebook.backend.service;

import com.facebook.backend.dto.response.NotificationResponse;
import com.facebook.backend.entity.Notification;
import com.facebook.backend.entity.Notification.NotificationType;
import com.facebook.backend.entity.User;
import com.facebook.backend.exception.ResourceNotFoundException;
import com.facebook.backend.exception.BadRequestException;
import com.facebook.backend.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public void createNotification(Long recipientId, Long actorId, NotificationType type, Long referenceId, String message) {
        User recipient = userService.findUserById(recipientId);
        User actor = userService.findUserById(actorId);

        Notification notification = Notification.builder()
                .recipient(recipient)
                .actor(actor)
                .type(type)
                .referenceId(referenceId)
                .message(message)
                .build();

        notification = notificationRepository.save(notification);

        NotificationResponse response = NotificationResponse.from(notification);
        messagingTemplate.convertAndSendToUser(
                recipientId.toString(),
                "/queue/notifications",
                response
        );
    }

    public Page<NotificationResponse> getNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(userId, pageable)
                .map(NotificationResponse::from);
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByRecipientIdAndReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));

        if (!notification.getRecipient().getId().equals(userId)) {
            throw new BadRequestException("You can only mark your own notifications as read");
        }

        notification.setRead(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsRead(userId);
    }
}
