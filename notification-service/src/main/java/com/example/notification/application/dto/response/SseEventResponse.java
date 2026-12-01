package com.example.notification.application.dto.response;

import java.util.Objects;
import java.util.UUID;

public record SseEventResponse<T>(String eventType, UUID eventId, T data) {
    public SseEventResponse {
        if (eventType == null || !eventType.matches("[A-Za-z0-9_-]+")) {
            throw new IllegalArgumentException("Loại event SSE không hợp lệ");
        }
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(data);
    }
}
