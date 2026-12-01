package com.example.auth_service.application.DTO.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record ShopRequestRejectedEventDto(UUID eventId, String eventType, Long requestId, Long userId,
                                          String shopName, String reason, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "SHOP_REQUEST_REJECTED";
}
