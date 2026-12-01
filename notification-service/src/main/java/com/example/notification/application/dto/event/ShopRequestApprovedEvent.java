package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record ShopRequestApprovedEvent(UUID eventId, String eventType, Long requestId, Long userId, String shopName,
                                       LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "SHOP_REQUEST_APPROVED";

    public ShopRequestApprovedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || requestId == null || requestId <= 0 || userId == null || userId <= 0
                || shopName == null || shopName.isBlank() || occurredAt == null) {
            throw new IllegalArgumentException("Event duyệt đơn mở shop không hợp lệ");
        }
    }
}
