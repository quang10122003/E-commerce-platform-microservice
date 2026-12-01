package com.example.notification.application.port.out;

import com.example.notification.application.dto.response.SseEventResponse;

public interface NotificationStreamPort {
    void publish(String key, SseEventResponse<?> event);

    // Phải gọi trong transaction đang hoạt động để không phát dữ liệu chưa commit hoặc đã rollback.
    void publishAfterCommit(String key, SseEventResponse<?> event);
}
