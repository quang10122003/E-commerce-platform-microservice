package com.example.notification.application.strategy.event;

import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.event.ShopRequestCreatedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ShopRequestCreatedEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return ShopRequestCreatedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        ShopRequestCreatedEvent event = objectMapperPort.readValue(message, ShopRequestCreatedEvent.class);
        userNotificationApplicationService.notifyActiveAdmins(new CreateNotificationCommand(
                event.eventId(),
                ShopRequestCreatedEvent.EVENT_TYPE,
                "Có yêu cầu mở shop mới",
                "Shop \"%s\" đã gửi yêu cầu mở quyền bán hàng.".formatted(event.shopName()),
                Constant.SHOP_REQUEST_REFERENCE,
                event.requestId(),
                event.occurredAt()
        ));
    }
}
