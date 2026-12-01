package com.example.producr_service.adapter.in.listener;

import com.example.producr_service.application.constant.Constant;
import com.example.producr_service.application.dto.outbox.FlashSaleCampaignPublishedOutboxPayload;
import com.example.producr_service.application.dto.outbox.OutboxEventDto;
import com.example.producr_service.application.port.in.PublishOutboxImmediatelyUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

@Slf4j
@Component
public class OutboxPublishAfterCommitListener {

    private final PublishOutboxImmediatelyUseCase publishOutboxImmediatelyUseCase;
    private final ExecutorService executor;

    public OutboxPublishAfterCommitListener(PublishOutboxImmediatelyUseCase publishOutboxImmediatelyUseCase,
            @Qualifier("backgroundExecutor") ExecutorService executor) {
        this.publishOutboxImmediatelyUseCase = publishOutboxImmediatelyUseCase;
        this.executor = executor;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAfterCommit(OutboxEventDto event) {
        if (!shouldPublishImmediately(event)) {
            return;
        }
        try {
            executor.execute(() -> publish(event));
        } catch (RejectedExecutionException exception) {
            log.warn("Hàng đợi gửi ngay outbox đã đầy, chờ bộ quét gửi: event_id={}, event_type={}",
                    event.eventId(), event.eventType());
        }
    }

    private boolean shouldPublishImmediately(OutboxEventDto event) {
        return Constant.CHECKOUT.equals(event.aggregateType())
                || (Constant.FLASH_SALE_CAMPAIGN.equals(event.aggregateType())
                        && FlashSaleCampaignPublishedOutboxPayload.EVENT_TYPE.equals(event.eventType()));
    }

    private void publish(OutboxEventDto event) {
        try {
            publishOutboxImmediatelyUseCase.publishImmediately(event);
        } catch (RuntimeException exception) {
            log.warn("Gửi ngay outbox thất bại, chờ bộ quét gửi lại: event_id={}, event_type={}, error={}",
                    event.eventId(), event.eventType(), exception.getMessage());
        }
    }
}
