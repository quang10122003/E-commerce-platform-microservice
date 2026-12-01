package com.example.notification.adapter.out.persistence.notification;

import com.example.common.exception.BusinessException;
import com.example.notification.application.error.NotificationError;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Base64;

@Component
public class NotificationCursorCodec {

    public String encode(Long userId, LocalDateTime occurredAt, Long notificationId) {
        String value = userId + "|" + occurredAt + "|" + notificationId;
        return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    public NotificationCursor decode(String encodedCursor, Long userId) {
        try {
            String value = new String(Base64.getUrlDecoder().decode(encodedCursor), StandardCharsets.UTF_8);
            String[] parts = value.split("\\|", -1);
            if (parts.length != 3 || !userId.equals(Long.valueOf(parts[0]))) {
                throw new IllegalArgumentException();
            }
            LocalDateTime occurredAt = LocalDateTime.parse(parts[1]);
            Long notificationId = Long.valueOf(parts[2]);
            if (notificationId <= 0) {
                throw new IllegalArgumentException();
            }
            return new NotificationCursor(occurredAt, notificationId);
        } catch (IllegalArgumentException | DateTimeParseException exception) {
            throw new BusinessException(NotificationError.NOTIFICATION_CURSOR_INVALID);
        }
    }

    public record NotificationCursor(LocalDateTime occurredAt, Long notificationId) {
    }
}
