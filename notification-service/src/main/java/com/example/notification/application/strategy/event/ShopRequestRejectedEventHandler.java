package com.example.notification.application.strategy.event;

import com.example.notification.application.dto.event.ShopRequestRejectedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ShopRequestRejectedEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return ShopRequestRejectedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        ShopRequestRejectedEvent event = objectMapperPort.readValue(message, ShopRequestRejectedEvent.class);
        userNotificationApplicationService.notifyUser(event.userId(), new CreateNotificationCommand(
                event.eventId(),
                ShopRequestRejectedEvent.EVENT_TYPE,
                "Đơn mở shop bị từ chối",
                "Đơn mở shop \"%s\" chưa được duyệt. Lý do: %s".formatted(event.shopName(), event.reason()),
                null,
                null,
                event.occurredAt()
        ));
    }
}
