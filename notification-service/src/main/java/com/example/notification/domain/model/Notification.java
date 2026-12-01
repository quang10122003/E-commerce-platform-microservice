package com.example.notification.domain.model;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public final class Notification {
    private final Long id;
    private final Long userId;
    private final UUID eventId;
    private final String type;
    private final String title;
    private final String content;
    private final String referenceType;
    private final Long referenceId;
    private final boolean read;
    private final LocalDateTime occurredAt;
    private final LocalDateTime createdAt;

    public Notification(Long id, Long userId, UUID eventId, String type, String title, String content,
                        String referenceType, Long referenceId, boolean read, LocalDateTime occurredAt,
                        LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.eventId = eventId;
        this.type = type;
        this.title = title;
        this.content = content;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.read = read;
        this.occurredAt = occurredAt;
        this.createdAt = createdAt;
    }

    public static Notification create(Long userId, UUID eventId, String type, String title, String content,
                                      String referenceType, Long referenceId, LocalDateTime occurredAt) {
        if (userId == null || userId <= 0 || isBlank(type) || isBlank(title) || isBlank(content)) {
            throw new IllegalArgumentException("Thông báo phải có người nhận, loại, tiêu đề và nội dung");
        }
        if ((referenceType == null) != (referenceId == null)) {
            throw new IllegalArgumentException("Loại và ID đối tượng liên quan phải đi cùng nhau");
        }
        Objects.requireNonNull(eventId);
        Objects.requireNonNull(occurredAt);
        return new Notification(null, userId, eventId, type, title, content, referenceType, referenceId,
                false, occurredAt, null);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public Long getId() {
        return id;
    }

    public Long getUserId() {
        return userId;
    }

    public UUID getEventId() {
        return eventId;
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public Long getReferenceId() {
        return referenceId;
    }

    public boolean isRead() {
        return read;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
