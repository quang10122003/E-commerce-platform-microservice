package com.example.notification.application.dto.event;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record FlashSaleCampaignPublishedEvent(UUID eventId, String eventType, Long campaignId, String name,
                                              LocalDateTime startsAt, LocalDateTime endsAt,
                                              LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "FLASH_SALE_CAMPAIGN_PUBLISHED";

    public FlashSaleCampaignPublishedEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || campaignId == null || campaignId <= 0 || name == null
                || startsAt == null || endsAt == null || occurredAt == null) {
            throw new IllegalArgumentException("Event phát hành Flash Sale không hợp lệ");
        }
    }
}
