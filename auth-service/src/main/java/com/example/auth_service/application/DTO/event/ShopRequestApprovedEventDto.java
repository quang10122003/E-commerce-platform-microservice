package com.example.auth_service.application.DTO.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record ShopRequestApprovedEventDto(UUID eventId, String eventType, Long requestId, Long userId,
                                          String shopName, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "SHOP_REQUEST_APPROVED";
}
