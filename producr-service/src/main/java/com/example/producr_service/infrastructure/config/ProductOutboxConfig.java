package com.example.producr_service.infrastructure.config;

import com.example.producr_service.application.dto.outbox.OutboxEventDto;
import com.example.producr_service.application.strategy.EventHandler;
import com.example.producr_service.application.port.out.Json.MapJsonToObjPort;
import com.example.producr_service.application.port.out.outbox.OutboxPort;
import com.example.producr_service.application.registry.OutboxEventHandlerRegistry;
import com.example.producr_service.application.service.StoredFileCleaner;
import com.example.producr_service.application.service.ProductOutboxStatusService;
import com.example.producr_service.application.service.ProductEmbeddingService;
import com.example.producr_service.application.service.ProductService;
import com.example.producr_service.application.strategy.outbox.CheckoutInventorySucceededOutboxHandler;
import com.example.producr_service.application.strategy.outbox.FlashSaleCampaignCreatedOutboxHandler;
import com.example.producr_service.application.strategy.outbox.FlashSaleCampaignPublishedOutboxHandler;
import com.example.producr_service.application.strategy.outbox.FlashSaleItemRegisteredOutboxHandler;
import com.example.producr_service.application.strategy.outbox.CheckoutInventoryFailedOutboxHandler;
import com.example.producr_service.application.strategy.outbox.CheckoutInventoryRolledBackOutboxHandler;
import com.example.producr_service.application.port.out.kafka.ProductEventPublisherPort;
import com.example.producr_service.application.strategy.outbox.ProductCreatedOutboxHandler;
import com.example.producr_service.application.strategy.outbox.ProductEmbeddingSyncOutboxHandler;
import com.example.producr_service.application.strategy.outbox.ProductUpdatedOutboxHandler;
import com.example.producr_service.application.strategy.outbox.StoredFilesDeleteOutboxHandler;
import com.example.producr_service.application.strategy.outbox.ProductvariantImagesDeleteOutboxHandler;
import com.example.producr_service.application.strategy.outbox.ProductDeletedOutboxHandler;
import com.example.producr_service.application.strategy.outbox.ProductvariantDeleteOutboxHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ProductOutboxConfig {
    @Bean
    EventHandler<OutboxEventDto> flashSaleCampaignCreatedOutboxHandler(ProductEventPublisherPort publisher) {
        return new FlashSaleCampaignCreatedOutboxHandler(publisher);
    }

    @Bean
    EventHandler<OutboxEventDto> flashSaleCampaignPublishedOutboxHandler(ProductEventPublisherPort publisher) {
        return new FlashSaleCampaignPublishedOutboxHandler(publisher);
    }

    @Bean
    EventHandler<OutboxEventDto> flashSaleItemRegisteredOutboxHandler(ProductEventPublisherPort publisher) {
        return new FlashSaleItemRegisteredOutboxHandler(publisher);
    }

    @Bean
    EventHandler<OutboxEventDto> checkoutInventorySucceededOutboxHandler(ProductEventPublisherPort publisher) {
        return new CheckoutInventorySucceededOutboxHandler(publisher);
    }

    @Bean
    EventHandler<OutboxEventDto> checkoutInventoryFailedOutboxHandler(ProductEventPublisherPort publisher) {
        return new CheckoutInventoryFailedOutboxHandler(publisher);
    }

    @Bean
    EventHandler<OutboxEventDto> checkoutInventoryRolledBackOutboxHandler(ProductEventPublisherPort publisher) {
        return new CheckoutInventoryRolledBackOutboxHandler(publisher);
    }

    @Bean
    EventHandler<OutboxEventDto> productEmbeddingSyncOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort, ProductEmbeddingService productEmbeddingService) {
        return new ProductEmbeddingSyncOutboxHandler(mapJsonToObjPort, productEmbeddingService);
    }


    // Khai báo kiểu cụ thể để một bean phục vụ cả bộ quét outbox lẫn luồng gửi ngay sau commit.
    @Bean
    ProductOutboxStatusService processProductOutboxUseCase(
            OutboxPort outboxPort,
            OutboxEventHandlerRegistry outboxEventHandlerRegistry
    ) {
        return new ProductOutboxStatusService(outboxPort, outboxEventHandlerRegistry);
    }

    // Đăng ký strategy đồng bộ Product qua các port của application.
    @Bean
    EventHandler<OutboxEventDto> productCreatedOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort,
            ProductService productService
    ) {
        return new ProductCreatedOutboxHandler(
                mapJsonToObjPort,
                productService
        );
    }

    // Đăng ký handler đọc lại sản phẩm đã lưu để cập nhật chỉ mục tìm kiếm.
    @Bean
    EventHandler<OutboxEventDto> productUpdatedOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort,
            ProductService productService
    ) {
        return new ProductUpdatedOutboxHandler(
                mapJsonToObjPort, productService);
    }

    // Đăng ký handler dọn ảnh sản phẩm sau khi event xóa được xử lý.
    @Bean
    EventHandler<OutboxEventDto> storedFilesDeleteOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort,
            StoredFileCleaner storedFileCleaner
    ) {
        return new StoredFilesDeleteOutboxHandler(mapJsonToObjPort, storedFileCleaner);
    }

    // Đăng ký handler dọn ảnh phân loại sau khi transaction xóa commit.
    @Bean
    EventHandler<OutboxEventDto> productvariantImagesDeleteOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort,
            StoredFileCleaner storedFileCleaner
    ) {
        return new ProductvariantImagesDeleteOutboxHandler(mapJsonToObjPort, storedFileCleaner);
    }

    // Đăng ký handler cập nhật chỉ mục và phát event Kafka sau khi xóa phân loại.
    @Bean
    EventHandler<OutboxEventDto> productvariantDeleteOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort,
            ProductService productService
    ) {
        return new ProductvariantDeleteOutboxHandler(
                mapJsonToObjPort, productService
        );
    }

    // Đăng ký handler xóa document tìm kiếm sau khi sản phẩm đã bị xóa.
    @Bean
    EventHandler<OutboxEventDto> productDeletedOutboxHandler(
            MapJsonToObjPort mapJsonToObjPort,
            ProductService productService
    ) {
        return new ProductDeletedOutboxHandler(mapJsonToObjPort, productService);
    }

    // Gom các strategy outbox để định tuyến theo eventType.
    @Bean
    OutboxEventHandlerRegistry outboxEventHandlerRegistry(
            List<EventHandler<OutboxEventDto>> eventHandlers
    ) {
        return new OutboxEventHandlerRegistry(eventHandlers);
    }
}
