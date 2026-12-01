package com.example.notification.application.port.in;

import com.example.notification.application.dto.response.UnreadNotificationCountResponse;

public interface GetUnreadNotificationCountUseCase {
    UnreadNotificationCountResponse getCurrentUserUnreadCount();
}
