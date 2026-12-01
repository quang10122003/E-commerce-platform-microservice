package com.example.order_service.application.dto.event;

import com.example.order_service.domain.model.OrderCancelReason;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrderCancelledByUserPayload(
        UUID eventId, String eventType, Long orderId, Long shopId, OrderCancelReason cancelReason,
        OffsetDateTime cancelledAt) {
    public static final String EVENT_TYPE = "ORDER_CANCELLED_BY_USER";
}
