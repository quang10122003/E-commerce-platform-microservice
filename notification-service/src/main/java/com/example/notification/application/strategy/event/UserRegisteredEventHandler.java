package com.example.notification.application.strategy.event;

import com.example.notification.application.strategy.EventHandler;
import com.example.notification.application.dto.event.UserRegisteredEvent;
import com.example.notification.application.service.EmailNotificationApplicationService;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;

public class UserRegisteredEventHandler implements EventHandler<String> {

    private final EmailNotificationApplicationService emailNotificationApplicationService;
    private final ObjectMapperPort objectMapperPort;

    public UserRegisteredEventHandler(
            EmailNotificationApplicationService emailNotificationApplicationService,
            ObjectMapperPort objectMapperPort
    ) {
        this.emailNotificationApplicationService = emailNotificationApplicationService;
        this.objectMapperPort = objectMapperPort;
    }

    @Override
    public String eventType() {
        return UserRegisteredEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        UserRegisteredEvent event = objectMapperPort.readValue(message, UserRegisteredEvent.class);
        emailNotificationApplicationService.sendEmailUserRegisteredUse(event);
    }
}
