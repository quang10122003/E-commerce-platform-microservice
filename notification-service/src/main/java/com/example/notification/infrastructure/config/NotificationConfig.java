package com.example.notification.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.notification.application.registry.KafkaEventHandlerRegistry;
import com.example.notification.application.dto.template.UserRegisteredEmailTemplate;
import com.example.notification.application.dto.template.CheckoutSucceededEmailTemplate;
import com.example.notification.application.dto.template.OrderCancelledByShopEmailTemplate;
import com.example.notification.application.dto.template.OrderStatusChangedEmailTemplate;
import com.example.notification.application.strategy.EventHandler;
import com.example.notification.application.strategy.event.UserRegisteredEventHandler;
import com.example.notification.application.service.EmailNotificationApplicationService;
import com.example.notification.application.service.AuthEventApplicationService;
import com.example.notification.application.port.in.ProcessAuthEventUseCase;
import com.example.notification.application.port.in.ProcessOrderEventUseCase;
import com.example.notification.application.port.out.NotificationStreamPort;
import com.example.notification.application.port.out.client.CheckoutAccessPort;
import com.example.notification.application.service.CheckoutNotificationApplicationService;
import com.example.notification.application.service.OrderEventApplicationService;
import com.example.notification.application.strategy.event.CheckoutSucceededEventHandler;
import com.example.notification.application.strategy.event.OrderCancelledByShopEventHandler;
import com.example.notification.application.strategy.event.OrderCancelledByUserEventHandler;
import com.example.notification.application.strategy.event.OrderStatusChangedEventHandler;
import com.example.notification.application.strategy.event.CheckoutFailedEventHandler;
import com.example.notification.application.port.out.mail.EmailSenderPort;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.port.out.client.CurrentUserPort;
import com.example.notification.application.port.out.client.ShopDirectoryPort;
import com.example.notification.application.port.out.client.BuyerDirectoryPort;
import com.example.notification.application.port.out.client.AdminDirectoryPort;
import com.example.notification.application.port.out.repo.NotificationRepositoryPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.event.FlashSaleCampaignCreatedEventHandler;
import com.example.notification.application.strategy.event.FlashSaleCampaignPublishedEventHandler;
import com.example.notification.application.strategy.event.FlashSaleItemRegisteredEventHandler;
import com.example.notification.application.strategy.event.ShopRequestApprovedEventHandler;
import com.example.notification.application.strategy.event.ShopRequestCreatedEventHandler;
import com.example.notification.application.strategy.event.ShopRequestRejectedEventHandler;
import com.example.notification.application.strategy.event.ShopLockChangedEventHandler;
import com.example.notification.application.strategy.event.UserLockChangedEventHandler;
import com.example.notification.application.strategy.event.UserDeletedEventHandler;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.time.Clock;

@Configuration
@Slf4j
public class NotificationConfig {

    @Bean
    UserNotificationApplicationService userNotificationApplicationService(
            NotificationRepositoryPort notificationRepositoryPort, NotificationStreamPort notificationStreamPort,
            ShopDirectoryPort shopDirectoryPort, BuyerDirectoryPort buyerDirectoryPort,
            AdminDirectoryPort adminDirectoryPort, CurrentUserPort currentUserPort, Clock clock) {
        return new UserNotificationApplicationService(notificationRepositoryPort, notificationStreamPort,
                shopDirectoryPort, buyerDirectoryPort, adminDirectoryPort, currentUserPort, clock);
    }

    @Bean
    FlashSaleCampaignCreatedEventHandler flashSaleCampaignCreatedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new FlashSaleCampaignCreatedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    FlashSaleCampaignPublishedEventHandler flashSaleCampaignPublishedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new FlashSaleCampaignPublishedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    FlashSaleItemRegisteredEventHandler flashSaleItemRegisteredEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new FlashSaleItemRegisteredEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    ShopRequestApprovedEventHandler shopRequestApprovedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new ShopRequestApprovedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    ShopRequestCreatedEventHandler shopRequestCreatedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new ShopRequestCreatedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    ShopRequestRejectedEventHandler shopRequestRejectedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new ShopRequestRejectedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    ShopLockChangedEventHandler shopLockChangedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new ShopLockChangedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    UserLockChangedEventHandler userLockChangedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new UserLockChangedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    UserDeletedEventHandler userDeletedEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new UserDeletedEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    EmailNotificationApplicationService sendEmailUserRegisteredUseCase(
            EmailSenderPort emailSenderPort,
            UserRegisteredEmailTemplate template,
            CheckoutSucceededEmailTemplate checkoutTemplate,
            OrderCancelledByShopEmailTemplate orderCancelledByShopTemplate,
            OrderStatusChangedEmailTemplate orderStatusChangedTemplate
    ) {
        return new EmailNotificationApplicationService(emailSenderPort, template, checkoutTemplate, orderCancelledByShopTemplate,
                orderStatusChangedTemplate);
    }

    @Bean
    UserRegisteredEventHandler userRegisteredEventHandler(
            EmailNotificationApplicationService emailNotificationApplicationService,
            ObjectMapperPort objectMapperPort
    ) {
        return new UserRegisteredEventHandler(emailNotificationApplicationService, objectMapperPort);
    }

    @Bean
    ProcessAuthEventUseCase processAuthEventUseCase(KafkaEventHandlerRegistry eventHandlerRegistry) {
        return new AuthEventApplicationService(eventHandlerRegistry);
    }

    @Bean
    ProcessOrderEventUseCase processOrderEventUseCase(KafkaEventHandlerRegistry eventHandlerRegistry) {
        return new OrderEventApplicationService(eventHandlerRegistry);
    }

    @Bean
    CheckoutSucceededEventHandler checkoutSucceededEventHandler(
            ObjectMapperPort objectMapperPort, CheckoutNotificationApplicationService service,
            EmailNotificationApplicationService emailService,
            UserNotificationApplicationService userNotificationApplicationService) {
        return new CheckoutSucceededEventHandler(objectMapperPort, service, emailService,
                userNotificationApplicationService);
    }

    @Bean
    CheckoutFailedEventHandler checkoutFailedEventHandler(
            ObjectMapperPort objectMapperPort, CheckoutNotificationApplicationService service) {
        return new CheckoutFailedEventHandler(objectMapperPort, service);
    }

    @Bean
    CheckoutNotificationApplicationService checkoutNotificationApplicationService(
            CheckoutAccessPort checkoutAccessPort, NotificationStreamPort notificationStreamPort) {
        return new CheckoutNotificationApplicationService(checkoutAccessPort, notificationStreamPort);
    }

    @Bean
    UserRegisteredEmailTemplate userRegisteredEmailTemplate(MailSenderProperties mailSenderProperties) {
        return new UserRegisteredEmailTemplate(mailSenderProperties.welcomeSender());
    }

    @Bean
    CheckoutSucceededEmailTemplate checkoutSucceededEmailTemplate(MailSenderProperties mailSenderProperties, Clock clock) {
        return new CheckoutSucceededEmailTemplate(mailSenderProperties.orderSender(), clock.getZone());
    }

    @Bean
    OrderCancelledByShopEmailTemplate orderCancelledByShopEmailTemplate(MailSenderProperties mailSenderProperties, Clock clock) {
        return new OrderCancelledByShopEmailTemplate(mailSenderProperties.orderSender(), clock.getZone());
    }

    // Gửi mail cho người mua khi Order Service phát event shop hủy đơn.
    @Bean
    OrderCancelledByShopEventHandler orderCancelledByShopEventHandler(
            ObjectMapperPort objectMapperPort, EmailNotificationApplicationService emailService,
            UserNotificationApplicationService userNotificationApplicationService) {
        return new OrderCancelledByShopEventHandler(objectMapperPort, emailService, userNotificationApplicationService);
    }

    @Bean
    OrderCancelledByUserEventHandler orderCancelledByUserEventHandler(
            ObjectMapperPort objectMapperPort, UserNotificationApplicationService userNotificationApplicationService) {
        return new OrderCancelledByUserEventHandler(objectMapperPort, userNotificationApplicationService);
    }

    @Bean
    OrderStatusChangedEmailTemplate orderStatusChangedEmailTemplate(MailSenderProperties mailSenderProperties, Clock clock) {
        return new OrderStatusChangedEmailTemplate(mailSenderProperties.orderSender(), clock.getZone());
    }

    // Gửi mail cho người mua khi shop xác nhận đơn hoặc giao cho đơn vị vận chuyển.
    @Bean
    OrderStatusChangedEventHandler orderStatusChangedEventHandler(
            ObjectMapperPort objectMapperPort, EmailNotificationApplicationService emailService,
            UserNotificationApplicationService userNotificationApplicationService) {
        return new OrderStatusChangedEventHandler(objectMapperPort, emailService, userNotificationApplicationService);
    }

    @Bean
    KafkaEventHandlerRegistry kafkaEventHandlerRegistry(
            List<EventHandler<String>> eventHandlers
    ) {
        if (eventHandlers.isEmpty()) {
            throw new IllegalStateException("Chưa đăng ký handler xử lý event Kafka");
        }
        log.info("Khởi tạo registry event Kafka: event_types={}",
                eventHandlers.stream().map(EventHandler<String>::eventType).toList());
        return new KafkaEventHandlerRegistry(eventHandlers);
    }
}
