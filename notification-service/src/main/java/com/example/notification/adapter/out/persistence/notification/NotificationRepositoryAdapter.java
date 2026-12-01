package com.example.notification.adapter.out.persistence.notification;

import com.example.common.response.ScrollResponse;
import com.example.notification.adapter.entity.NotificationEntity;
import com.example.notification.adapter.mapper.NotificationMapper;
import com.example.notification.adapter.out.persistence.notification.NotificationCursorCodec.NotificationCursor;
import com.example.notification.application.port.out.repo.NotificationRepositoryPort;
import com.example.notification.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class NotificationRepositoryAdapter implements NotificationRepositoryPort {
    private static final int NOTIFICATION_SCROLL_SIZE = 20;

    private final NotificationJpa notificationJpa;
    private final NotificationMapper notificationMapper;
    private final NotificationCursorCodec notificationCursorCodec;

    @Override
    public Set<Long> findNotifiedUserIds(UUID eventId) {
        return notificationJpa.findUserIdsByEventId(eventId.toString());
    }

    @Override
    public List<Notification> saveAll(List<Notification> notifications) {
        return notificationJpa.saveAll(notifications.stream().map(notificationMapper::toNewEntity).toList())
                .stream().map(notificationMapper::toDomain).toList();
    }

    @Override
    public int markReadByIdAndUserId(Long notificationId, Long userId) {
        return notificationJpa.markReadByIdAndUserId(notificationId, userId);
    }

    @Override
    public int markAllReadByUserId(Long userId) {
        return notificationJpa.markAllReadByUserId(userId);
    }

    @Override
    public long countUnreadByUserId(Long userId) {
        return notificationJpa.countByUserIdAndReadFalse(userId);
    }

    @Override
    public int deleteAllByUserId(Long userId) {
        return notificationJpa.deleteAllByUserId(userId);
    }

    @Override
    public ScrollResponse<Notification> findByUserIdNewestFirst(Long userId, String cursor) {
        PageRequest limit = PageRequest.of(0, NOTIFICATION_SCROLL_SIZE + 1);
        List<NotificationEntity> notifications;
        if (cursor == null) {
            notifications = notificationJpa.findByUserIdOrderByOccurredAtDescIdDesc(userId, limit);
        } else {
            NotificationCursor position = notificationCursorCodec.decode(cursor, userId);
            notifications = notificationJpa.findBeforeCursor(userId, position.occurredAt(),
                    position.notificationId(), limit);
        }
        boolean hasNext = notifications.size() > NOTIFICATION_SCROLL_SIZE;
        List<NotificationEntity> visibleNotifications = notifications.stream().limit(NOTIFICATION_SCROLL_SIZE).toList();
        String nextCursor = null;
        if (hasNext) {
            NotificationEntity lastNotification = visibleNotifications.getLast();
            nextCursor = notificationCursorCodec.encode(userId, lastNotification.getOccurredAt(),
                    lastNotification.getId());
        }
        return new ScrollResponse<>(visibleNotifications.stream().map(notificationMapper::toDomain).toList(),
                nextCursor, hasNext);
    }
}
