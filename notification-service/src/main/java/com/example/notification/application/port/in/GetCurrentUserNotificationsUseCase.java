package com.example.notification.application.port.in;

import com.example.common.response.ScrollResponse;
import com.example.notification.application.dto.response.NotificationResponse;

public interface GetCurrentUserNotificationsUseCase {
    ScrollResponse<NotificationResponse> getCurrentUserNotificationsNewestFirst(String cursor);
}
