package com.example.notification.application.dto.request;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateNotificationCommand(UUID eventId, String type, String title, String content,
                                        String referenceType, Long referenceId, LocalDateTime occurredAt) {
}
