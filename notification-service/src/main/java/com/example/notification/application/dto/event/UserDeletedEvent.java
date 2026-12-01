package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record UserDeletedEvent(UUID eventId, String eventType, Long userId, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "USER_DELETED";

    public UserDeletedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || userId == null || userId <= 0 || occurredAt == null) {
            throw new IllegalArgumentException("Event xóa tài khoản không hợp lệ");
        }
    }
}
