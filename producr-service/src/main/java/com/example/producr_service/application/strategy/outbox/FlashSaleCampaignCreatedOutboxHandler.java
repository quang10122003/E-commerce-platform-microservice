package com.example.producr_service.application.strategy.outbox;

import com.example.producr_service.application.dto.outbox.FlashSaleCampaignCreatedOutboxPayload;
import com.example.producr_service.application.dto.outbox.OutboxEventDto;
import com.example.producr_service.application.port.out.kafka.ProductEventPublisherPort;
import com.example.producr_service.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FlashSaleCampaignCreatedOutboxHandler implements EventHandler<OutboxEventDto> {
    private final ProductEventPublisherPort publisher;

    @Override
    public String eventType() {
        return FlashSaleCampaignCreatedOutboxPayload.EVENT_TYPE;
    }

    @Override
    public void handle(OutboxEventDto event) {
        publisher.publish(event);
    }
}
