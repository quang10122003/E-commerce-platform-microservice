package com.example.producr_service.application.dto.outbox;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record FlashSaleItemRegisteredOutboxPayload(UUID eventId, String eventType, Long campaignId, Long shopId,
                                                    Long variantId, String productName, BigDecimal discountPercent,
                                                    int registeredQuantity, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "FLASH_SALE_ITEM_REGISTERED";
}
