package com.example.producr_service.application.strategy.outbox;

import com.example.producr_service.application.dto.outbox.FlashSaleCampaignPublishedOutboxPayload;
import com.example.producr_service.application.dto.outbox.OutboxEventDto;
import com.example.producr_service.application.port.out.kafka.ProductEventPublisherPort;
import com.example.producr_service.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FlashSaleCampaignPublishedOutboxHandler implements EventHandler<OutboxEventDto> {
    private final ProductEventPublisherPort publisher;

    @Override
    public String eventType() {
        return FlashSaleCampaignPublishedOutboxPayload.EVENT_TYPE;
    }

    @Override
    public void handle(OutboxEventDto event) {
        publisher.publish(event);
    }
}
