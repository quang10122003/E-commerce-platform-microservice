package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record FlashSaleCampaignCreatedEvent(UUID eventId, String eventType, Long campaignId, String name,
                                            LocalDateTime registrationDeadline, LocalDateTime startsAt,
                                            LocalDateTime endsAt, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "FLASH_SALE_CAMPAIGN_CREATED";

    public FlashSaleCampaignCreatedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || campaignId == null || campaignId <= 0 || name == null
                || registrationDeadline == null || startsAt == null || endsAt == null || occurredAt == null) {
            throw new IllegalArgumentException("Event tạo flash sale không hợp lệ");
        }
    }
}
