package com.example.producr_service.application.port.in;

import com.example.producr_service.application.dto.outbox.OutboxEventDto;

public interface PublishOutboxImmediatelyUseCase {
    void publishImmediately(OutboxEventDto event);
}
