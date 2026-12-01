package com.example.notification.application.constant;

public final class Constant {
    public static final String AUTH_EVENTS_TOPIC = "auth-service.events";
    public static final String PRODUCT_EVENTS_TOPIC = "product-service.events";
    public static final String ORDER_EVENTS_TOPIC = "order-service.events";
    public static final String DEAD_LETTER_TOPIC = "notification-service.DLT";
    public static final String USER_STREAM_KEY_PREFIX = "user:";
    public static final String NOTIFICATION_CREATED_SSE_EVENT = "NOTIFICATION_CREATED";
    public static final String FLASH_SALE_CAMPAIGN_REFERENCE = "FLASH_SALE_CAMPAIGN";
    public static final String ORDER_REFERENCE = "ORDER";
    public static final String SHOP_REQUEST_REFERENCE = "SHOP_REQUEST";
    public static final String NEW_ORDER_RECEIVED_NOTIFICATION_TYPE = "NEW_ORDER_RECEIVED";
    public static final String ORDER_STATUS_CHANGED_NOTIFICATION_TYPE = "ORDER_STATUS_CHANGED";

    private Constant() {
    }
}
