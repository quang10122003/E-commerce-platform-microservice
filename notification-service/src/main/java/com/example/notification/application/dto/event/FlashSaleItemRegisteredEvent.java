package com.example.notification.application.dto.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record FlashSaleItemRegisteredEvent(UUID eventId, String eventType, Long campaignId, Long shopId,
                                           Long variantId, String productName, BigDecimal discountPercent,
                                           int registeredQuantity, LocalDateTime occurredAt) {
    public static final String EVENT_TYPE = "FLASH_SALE_ITEM_REGISTERED";

    public FlashSaleItemRegisteredEvent {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || campaignId == null || campaignId <= 0 || shopId == null || shopId <= 0
                || variantId == null || variantId <= 0 || productName == null || productName.isBlank()
                || discountPercent == null || registeredQuantity <= 0 || occurredAt == null) {
            throw new IllegalArgumentException("Event đăng ký sản phẩm Flash Sale không hợp lệ");
        }
    }
}
