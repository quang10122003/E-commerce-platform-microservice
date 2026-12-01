package com.example.notification.application.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Positive;

public record MarkNotificationsReadRequest(@Positive Long notificationId, Boolean all) {

    // Bắt buộc chọn đúng một trong hai để tránh lỡ tay đánh dấu toàn bộ khi gửi thiếu id.
    @AssertTrue(message = "Chỉ truyền notificationId hoặc all = true")
    public boolean isSingleTarget() {
        return Boolean.TRUE.equals(all) != (notificationId != null);
    }

    public boolean markAll() {
        return Boolean.TRUE.equals(all);
    }
}
