package com.example.auth_service.application.DTO.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserLockChangedEventDto(UUID eventId, String eventType, Long userId, boolean locked,
                                     LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "USER_LOCK_CHANGED";
}
