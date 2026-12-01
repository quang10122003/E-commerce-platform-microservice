package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record ShopLockChangedEvent(UUID eventId, String eventType, Long shopId, boolean locked,
                                   LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "SHOP_LOCK_CHANGED";

    public ShopLockChangedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || shopId == null || shopId <= 0 || occurredAt == null) {
            throw new IllegalArgumentException("Event thay đổi trạng thái khóa shop không hợp lệ");
        }
    }
}
