package com.example.notification.application.dto.event;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.UUID;

// Order Service phát khi shop hủy đơn; người mua nhận thông báo trong ứng dụng và email.
public record OrderCancelledByShopNotification(
        UUID eventId, String eventType, Long orderId, Long checkoutId, Long buyerId, String shopName, String buyerEmail,
        String buyerFullName, String cancelReason, BigDecimal totalAmount, OffsetDateTime cancelledAt
) {
    public static final String EVENT_TYPE = "ORDER_CANCELLED_BY_SHOP";

    public OrderCancelledByShopNotification {
        Objects.requireNonNull(eventId);
        if (!EVENT_TYPE.equals(eventType) || orderId == null || orderId <= 0
                || (buyerId != null && buyerId <= 0) || totalAmount == null || cancelledAt == null) {
            throw new IllegalArgumentException("Event shop hủy đơn không hợp lệ");
        }
    }
}
