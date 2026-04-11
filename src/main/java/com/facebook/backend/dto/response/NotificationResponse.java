package com.facebook.backend.dto.response;

import com.facebook.backend.entity.Notification;
import com.facebook.backend.entity.Notification.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private String actorName;
    private String actorProfileImageUrl;
    private NotificationType type;
    private Long referenceId;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;

    public static NotificationResponse from(Notification notification) {
        return NotificationResponse.builder()
                .id(notification.getId())
                .actorName(notification.getActor().getFirstName() + " " + notification.getActor().getLastName())
                .actorProfileImageUrl(notification.getActor().getProfileImageUrl())
                .type(notification.getType())
                .referenceId(notification.getReferenceId())
                .message(notification.getMessage())
                .read(notification.isRead())
                .createdAt(notification.getCreatedAt())
                .build();
    }
}
