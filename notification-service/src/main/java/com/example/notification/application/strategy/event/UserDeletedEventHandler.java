package com.example.notification.application.strategy.event;

import com.example.notification.application.dto.event.UserDeletedEvent;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserDeletedEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return UserDeletedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        UserDeletedEvent event = objectMapperPort.readValue(message, UserDeletedEvent.class);
        userNotificationApplicationService.deleteUserNotifications(event.userId());
    }
}
