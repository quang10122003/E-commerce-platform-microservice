package com.example.notification.adapter.out.persistence.notification;

import com.example.notification.adapter.entity.NotificationEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public interface NotificationJpa extends JpaRepository<NotificationEntity, Long> {

    @Query("select n.userId from NotificationEntity n where n.eventId = :eventId")
    Set<Long> findUserIdsByEventId(@Param("eventId") String eventId);

    @Modifying
    @Query("update NotificationEntity n set n.read = true where n.id = :notificationId and n.userId = :userId and n.read = false")
    int markReadByIdAndUserId(@Param("notificationId") Long notificationId, @Param("userId") Long userId);

    @Modifying
    @Query("update NotificationEntity n set n.read = true where n.userId = :userId and n.read = false")
    int markAllReadByUserId(@Param("userId") Long userId);

    long countByUserIdAndReadFalse(Long userId);

    @Modifying
    @Query("delete from NotificationEntity n where n.userId = :userId")
    int deleteAllByUserId(@Param("userId") Long userId);

    List<NotificationEntity> findByUserIdOrderByOccurredAtDescIdDesc(Long userId, Pageable pageable);

    // ID phân định các thông báo cùng thời điểm để chuyển trang không bị lặp hoặc bỏ sót.
    @Query("""
            select n from NotificationEntity n
            where n.userId = :userId
              and (n.occurredAt < :occurredAt
                or (n.occurredAt = :occurredAt and n.id < :notificationId))
            order by n.occurredAt desc, n.id desc
            """)
    List<NotificationEntity> findBeforeCursor(@Param("userId") Long userId,
                                              @Param("occurredAt") LocalDateTime occurredAt,
                                              @Param("notificationId") Long notificationId, Pageable pageable);
}
