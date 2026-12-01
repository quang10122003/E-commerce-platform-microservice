package com.example.notification.application.strategy.event;

import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.event.OrderCancelledByUserNotification;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class OrderCancelledByUserEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return OrderCancelledByUserNotification.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        OrderCancelledByUserNotification event = objectMapperPort.readValue(message,
                OrderCancelledByUserNotification.class);
        userNotificationApplicationService.notifyShop(event.shopId(), new CreateNotificationCommand(
                event.eventId(),
                OrderCancelledByUserNotification.EVENT_TYPE,
                "Đơn hàng #%d đã bị hủy".formatted(event.orderId()),
                "Người mua đã hủy đơn hàng #%d.".formatted(event.orderId()),
                Constant.ORDER_REFERENCE,
                event.orderId(),
                event.cancelledAt().toLocalDateTime()
        ));
    }
}
