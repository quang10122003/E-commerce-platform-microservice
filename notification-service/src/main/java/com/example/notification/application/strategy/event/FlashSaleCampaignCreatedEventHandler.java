package com.example.notification.application.strategy.event;

import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.event.FlashSaleCampaignCreatedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
public class FlashSaleCampaignCreatedEventHandler implements EventHandler<String> {
    private static final DateTimeFormatter DISPLAY_TIME = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return FlashSaleCampaignCreatedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        FlashSaleCampaignCreatedEvent event = objectMapperPort.readValue(message, FlashSaleCampaignCreatedEvent.class);
        userNotificationApplicationService.notifyActiveShops(new CreateNotificationCommand(
                event.eventId(),
                FlashSaleCampaignCreatedEvent.EVENT_TYPE,
                "Flash sale mới: " + event.name(),
                "Đăng ký sản phẩm trước %s. Chương trình diễn ra từ %s đến %s.".formatted(
                        event.registrationDeadline().format(DISPLAY_TIME),
                        event.startsAt().format(DISPLAY_TIME),
                        event.endsAt().format(DISPLAY_TIME)),
                Constant.FLASH_SALE_CAMPAIGN_REFERENCE,
                event.campaignId(),
                event.occurredAt()
        ));
    }
}
