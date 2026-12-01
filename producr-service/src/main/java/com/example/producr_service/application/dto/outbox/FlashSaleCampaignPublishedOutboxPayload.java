package com.example.producr_service.application.dto.outbox;

import java.time.LocalDateTime;
import java.util.UUID;

public record FlashSaleCampaignPublishedOutboxPayload(UUID eventId, String eventType, Long campaignId, String name,
                                                      LocalDateTime startsAt, LocalDateTime endsAt,
                                                      LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "FLASH_SALE_CAMPAIGN_PUBLISHED";
}
