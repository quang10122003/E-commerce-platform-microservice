package com.example.notification.application.strategy.event;

import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.event.FlashSaleItemRegisteredEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FlashSaleItemRegisteredEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return FlashSaleItemRegisteredEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        FlashSaleItemRegisteredEvent event = objectMapperPort.readValue(message, FlashSaleItemRegisteredEvent.class);
        userNotificationApplicationService.notifyActiveAdmins(new CreateNotificationCommand(
                event.eventId(),
                FlashSaleItemRegisteredEvent.EVENT_TYPE,
                "Có sản phẩm mới đăng ký Flash Sale",
                "Shop #%d đăng ký sản phẩm \"%s\" vào chương trình Flash Sale #%d."
                        .formatted(event.shopId(), event.productName(), event.campaignId()),
                Constant.FLASH_SALE_CAMPAIGN_REFERENCE,
                event.campaignId(),
                event.occurredAt()
        ));
    }
}
