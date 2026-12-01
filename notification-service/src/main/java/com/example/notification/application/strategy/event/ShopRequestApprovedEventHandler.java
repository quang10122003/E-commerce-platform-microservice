package com.example.notification.application.strategy.event;

import com.example.notification.application.dto.event.ShopRequestApprovedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ShopRequestApprovedEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return ShopRequestApprovedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        ShopRequestApprovedEvent event = objectMapperPort.readValue(message, ShopRequestApprovedEvent.class);
        userNotificationApplicationService.notifyUser(event.userId(), new CreateNotificationCommand(
                event.eventId(),
                ShopRequestApprovedEvent.EVENT_TYPE,
                "Đơn mở shop đã được duyệt",
                "Shop \"%s\" đã được duyệt. Bạn có thể bắt đầu bán hàng trên Kênh người bán.".formatted(event.shopName()),
                null,
                null,
                event.occurredAt()
        ));
    }
}
