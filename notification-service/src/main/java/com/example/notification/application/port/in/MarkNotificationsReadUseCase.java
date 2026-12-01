package com.example.notification.application.port.in;

import com.example.notification.application.dto.request.MarkNotificationsReadRequest;
import com.example.notification.application.dto.response.MarkNotificationsReadResponse;

public interface MarkNotificationsReadUseCase {
    MarkNotificationsReadResponse markCurrentUserNotificationsRead(MarkNotificationsReadRequest request);
}
