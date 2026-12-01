package com.example.order_service.application.dto.event;

import com.example.order_service.domain.model.OrderCancelReason;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

// Event mang snapshot người mua để Notification lưu thông báo và gửi mail mà không gọi ngược Order Service.
public record OrderCancelledByShopPayload(
        UUID eventId, String eventType, Long orderId, Long checkoutId, Long buyerId, String shopName, String buyerEmail,
        String buyerFullName, OrderCancelReason cancelReason, BigDecimal totalAmount, OffsetDateTime cancelledAt) {
    public static final String EVENT_TYPE = "ORDER_CANCELLED_BY_SHOP";
}
