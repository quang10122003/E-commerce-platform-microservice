package com.example.notification.application.strategy.event;

import com.example.notification.application.dto.event.UserLockChangedEvent;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.port.out.objectMapper.ObjectMapperPort;
import com.example.notification.application.service.UserNotificationApplicationService;
import com.example.notification.application.strategy.EventHandler;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class UserLockChangedEventHandler implements EventHandler<String> {
    private final ObjectMapperPort objectMapperPort;
    private final UserNotificationApplicationService userNotificationApplicationService;

    @Override
    public String eventType() {
        return UserLockChangedEvent.EVENT_TYPE;
    }

    @Override
    public void handle(String message) {
        UserLockChangedEvent event = objectMapperPort.readValue(message, UserLockChangedEvent.class);
        userNotificationApplicationService.notifyUser(event.userId(), new CreateNotificationCommand(
                event.eventId(),
                UserLockChangedEvent.EVENT_TYPE,
                event.locked() ? "Tài khoản của bạn đã bị khóa" : "Tài khoản của bạn đã được mở khóa",
                event.locked()
                        ? "Tài khoản hiện không thể sử dụng. Vui lòng liên hệ quản trị viên để biết thêm chi tiết."
                        : "Tài khoản có thể tiếp tục hoạt động bình thường.",
                null,
                null,
                event.occurredAt()
        ));
    }
}
