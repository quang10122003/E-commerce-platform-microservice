package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record ShopRequestRejectedEvent(UUID eventId, String eventType, Long requestId, Long userId, String shopName,
                                       String reason, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "SHOP_REQUEST_REJECTED";

    public ShopRequestRejectedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || requestId == null || requestId <= 0 || userId == null || userId <= 0
                || shopName == null || shopName.isBlank() || reason == null || reason.isBlank() || occurredAt == null) {
            throw new IllegalArgumentException("Event từ chối đơn mở shop không hợp lệ");
        }
    }
}
