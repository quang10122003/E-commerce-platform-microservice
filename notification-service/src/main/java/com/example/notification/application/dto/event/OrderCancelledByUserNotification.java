package com.example.notification.application.dto.event;

import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

public record OrderCancelledByUserNotification(
        UUID eventId, String eventType, Long orderId, Long shopId, String cancelReason, OffsetDateTime cancelledAt) {
    public static final String EVENT_TYPE = "ORDER_CANCELLED_BY_USER";

    public OrderCancelledByUserNotification {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || orderId == null || orderId <= 0 || shopId == null || shopId <= 0
                || cancelledAt == null) {
            throw new IllegalArgumentException("Event người mua hủy đơn không hợp lệ");
        }
    }
}
