package com.example.notification.adapter.mapper;

import com.example.notification.adapter.entity.NotificationEntity;
import com.example.notification.domain.model.Notification;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class NotificationMapper {

    public NotificationEntity toNewEntity(Notification notification) {
        return new NotificationEntity(notification.getUserId(), notification.getEventId().toString(),
                notification.getType(), notification.getTitle(), notification.getContent(),
                notification.getReferenceType(), notification.getReferenceId(), notification.isRead(),
                notification.getOccurredAt());
    }

    public Notification toDomain(NotificationEntity entity) {
        return new Notification(entity.getId(), entity.getUserId(), UUID.fromString(entity.getEventId()),
                entity.getType(), entity.getTitle(), entity.getContent(), entity.getReferenceType(),
                entity.getReferenceId(), entity.isRead(), entity.getOccurredAt(), entity.getCreatedAt());
    }
}
