package com.example.notification.application.dto.response;

import com.example.notification.domain.model.Notification;

import java.time.OffsetDateTime;
import java.time.ZoneId;

public record NotificationResponse(Long id, String type, String title, String content, String referenceType,
                                   Long referenceId, boolean read, OffsetDateTime occurredAt) {

    public static NotificationResponse from(Notification notification, ZoneId zoneId) {
        return new NotificationResponse(notification.getId(), notification.getType(), notification.getTitle(),
                notification.getContent(), notification.getReferenceType(), notification.getReferenceId(),
                notification.isRead(), notification.getOccurredAt().atZone(zoneId).toOffsetDateTime());
    }
}
