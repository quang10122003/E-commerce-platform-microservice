package com.example.notification.application.strategy.event;

import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.event.OrderCancelledByShopNotification;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.EmailNotificationApplicationService;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrderCancelledByShopEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final EmailNotificationApplicationService emailService;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return OrderCancelledByShopNotification.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        OrderCancelledByShopNotification event = objectMapperPort.readValue(message,
                OrderCancelledByShopNotification.class);
        if (event.buyerId() != null) {
            userNotificationApplicationService.notifyUser(event.buyerId(), new CreateNotificationCommand(
                    event.eventId(),
                    OrderCancelledByShopNotification.EVENT_TYPE,
                    "Đơn hàng #%d đã bị shop hủy".formatted(event.orderId()),
                    "%s đã hủy đơn hàng #%d. Lý do: %s".formatted(event.shopName(), event.orderId(), event.cancelReason()),
                    Constant.ORDER_REFERENCE,
                    event.orderId(),
                    event.cancelledAt().toLocalDateTime()
            ));
        }
        emailService.sendOrderCancelledByShopEmail(event);
    }
}
