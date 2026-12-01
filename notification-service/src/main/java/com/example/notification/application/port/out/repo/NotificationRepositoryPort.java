package com.example.notification.application.port.out.repo;

import com.example.common.response.ScrollResponse;
import com.example.notification.domain.model.Notification;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface NotificationRepositoryPort {
    Set<Long> findNotifiedUserIds(UUID eventId);

    List<Notification> saveAll(List<Notification> notifications);

    ScrollResponse<Notification> findByUserIdNewestFirst(Long userId, String cursor);

    int markReadByIdAndUserId(Long notificationId, Long userId);

    int markAllReadByUserId(Long userId);

    long countUnreadByUserId(Long userId);

    int deleteAllByUserId(Long userId);
}
