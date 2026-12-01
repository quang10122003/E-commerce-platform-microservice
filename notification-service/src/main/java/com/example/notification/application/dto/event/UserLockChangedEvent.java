package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record UserLockChangedEvent(UUID eventId, String eventType, Long userId, boolean locked,
                                   LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "USER_LOCK_CHANGED";

    public UserLockChangedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || userId == null || userId <= 0 || occurredAt == null) {
            throw new IllegalArgumentException("Event thay đổi trạng thái khóa tài khoản không hợp lệ");
        }
    }
}
