package com.example.notification.application.strategy.event;

import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.event.FlashSaleCampaignPublishedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
public class FlashSaleCampaignPublishedEventHandler implements EventHandler<String> {
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return FlashSaleCampaignPublishedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        FlashSaleCampaignPublishedEvent event = objectMapperPort.readValue(message,
                FlashSaleCampaignPublishedEvent.class);
        userNotificationApplicationService.notifyActiveBuyers(new CreateNotificationCommand(
                event.eventId(),
                FlashSaleCampaignPublishedEvent.EVENT_TYPE,
                "Flash Sale đã bắt đầu: " + event.name(),
                "Ưu đãi diễn ra đến %s. Khám phá các sản phẩm đang giảm giá ngay.".formatted(
                        event.endsAt().format(DISPLAY_TIME)),
                Constant.FLASH_SALE_CAMPAIGN_REFERENCE,
                event.campaignId(),
                event.occurredAt()
        ));
    }
}
