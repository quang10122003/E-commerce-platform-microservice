package com.example.producr_service.application.strategy.outbox;

import com.example.producr_service.application.dto.outbox.FlashSaleItemRegisteredOutboxPayload;
import com.example.producr_service.application.dto.outbox.OutboxEventDto;
import com.example.producr_service.application.port.out.kafka.ProductEventPublisherPort;
import com.example.producr_service.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class FlashSaleItemRegisteredOutboxHandler implements EventHandler<OutboxEventDto> {
    private final ProductEventPublisherPort publisher;

    @Override
    public String eventType() {
        return FlashSaleItemRegisteredOutboxPayload.EVENT_TYPE;
    }

    @Override
    public void handle(OutboxEventDto event) {
        publisher.publish(event);
    }
}
