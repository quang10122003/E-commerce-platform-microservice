package com.example.auth_service.application.strategy.outbox;

import com.example.auth_service.application.DTO.OutboxEventDto;
import com.example.auth_service.application.DTO.event.ShopRequestCreatedEventDto;
import com.example.auth_service.application.port.out.AuthEventPublisherPort;
import com.example.auth_service.application.strategy.EventHandler;

public class ShopRequestCreatedOutboxHandler implements EventHandler<OutboxEventDto> {
    private final AuthEventPublisherPort authEventPublisherPort;

    public ShopRequestCreatedOutboxHandler(AuthEventPublisherPort authEventPublisherPort) {
        this.authEventPublisherPort = authEventPublisherPort;
    }

    @Override
    public String eventType() {
        return ShopRequestCreatedEventDto.EVENT_TYPE;
    }

    @Override
    public void handle(OutboxEventDto event) {
        authEventPublisherPort.publish(event);
    }
}
