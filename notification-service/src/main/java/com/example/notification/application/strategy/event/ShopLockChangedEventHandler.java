package com.example.notification.application.strategy.event;

import com.example.notification.application.dto.event.ShopLockChangedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ShopLockChangedEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return ShopLockChangedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        ShopLockChangedEvent event = objectMapperPort.readValue(message, ShopLockChangedEvent.class);
        userNotificationApplicationService.notifyShop(event.shopId(), new CreateNotificationCommand(
                event.eventId(),
                ShopLockChangedEvent.EVENT_TYPE,
                event.locked() ? "Shop của bạn đã bị khóa" : "Shop của bạn đã được mở khóa",
                event.locked()
                        ? "Shop tạm ngừng hoạt động. Vui lòng liên hệ quản trị viên để biết thêm chi tiết."
                        : "Shop có thể tiếp tục hoạt động bình thường.",
                null,
                null,
                event.occurredAt()
        ));
    }
}
