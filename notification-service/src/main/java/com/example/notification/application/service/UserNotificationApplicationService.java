package com.example.notification.application.service;

import com.example.common.error.AuthorizationError;
import com.example.common.exception.BusinessException;
import com.example.common.response.ScrollResponse;
import com.example.notification.application.constant.Constant;
import com.example.notification.application.dto.response.CurrentUserInfoResponse;
import com.example.notification.application.port.in.GetCurrentUserNotificationsUseCase;
import com.example.notification.application.port.in.MarkNotificationsReadUseCase;
import com.example.notification.application.port.in.GetUnreadNotificationCountUseCase;
import com.example.notification.application.dto.response.UnreadNotificationCountResponse;
import com.example.notification.application.dto.event.CheckoutSucceededNotification;
import com.example.notification.application.dto.event.OrderStatusChangedNotification;
import com.example.notification.application.dto.request.MarkNotificationsReadRequest;
import com.example.notification.application.dto.response.MarkNotificationsReadResponse;
import com.example.notification.application.dto.request.CreateNotificationCommand;
import com.example.notification.application.dto.response.NotificationResponse;
import com.example.notification.application.dto.response.SseEventResponse;
import com.example.notification.application.port.in.ResolveNotificationStreamKeyUseCase;
import com.example.notification.application.port.out.NotificationStreamPort;
import com.example.notification.application.port.out.client.CurrentUserPort;
import com.example.notification.application.port.out.client.ShopDirectoryPort;
import com.example.notification.application.port.out.client.BuyerDirectoryPort;
import com.example.notification.application.port.out.client.AdminDirectoryPort;
import com.example.notification.application.port.out.repo.NotificationRepositoryPort;
import com.example.notification.domain.model.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
public class UserNotificationApplicationService implements ResolveNotificationStreamKeyUseCase,
        GetCurrentUserNotificationsUseCase, MarkNotificationsReadUseCase,
        GetUnreadNotificationCountUseCase {
    private final NotificationRepositoryPort notificationRepositoryPort;
    private final NotificationStreamPort notificationStreamPort;
    private final ShopDirectoryPort shopDirectoryPort;
    private final BuyerDirectoryPort buyerDirectoryPort;
    private final AdminDirectoryPort adminDirectoryPort;
    private final CurrentUserPort currentUserPort;
    private final Clock clock;

    @Override
    public String resolveCurrentUserStreamKey() {
        return Constant.USER_STREAM_KEY_PREFIX + getAuthenticatedUserIdOrThrow();
    }

    @Override
    @Transactional(readOnly = true)
    public ScrollResponse<NotificationResponse> getCurrentUserNotificationsNewestFirst(String cursor) {
        ScrollResponse<Notification> notifications = notificationRepositoryPort
                .findByUserIdNewestFirst(getAuthenticatedUserIdOrThrow(), cursor);
        List<NotificationResponse> items = notifications.items().stream()
                .map(notification -> NotificationResponse.from(notification, clock.getZone()))
                .toList();
        return new ScrollResponse<>(items, notifications.nextCursor(), notifications.hasNext());
    }

    @Override
    @Transactional(readOnly = true)
    public UnreadNotificationCountResponse getCurrentUserUnreadCount() {
        return new UnreadNotificationCountResponse(
                notificationRepositoryPort.countUnreadByUserId(getAuthenticatedUserIdOrThrow()));
    }

    // Lọc theo người dùng trong token; id của người khác hoặc đã đọc chỉ cập nhật 0 dòng, không báo lỗi.
    @Override
    @Transactional
    public MarkNotificationsReadResponse markCurrentUserNotificationsRead(MarkNotificationsReadRequest request) {
        Long userId = getAuthenticatedUserIdOrThrow();
        int updatedCount = request.markAll()
                ? notificationRepositoryPort.markAllReadByUserId(userId)
                : notificationRepositoryPort.markReadByIdAndUserId(request.notificationId(), userId);
        log.info("Đánh dấu thông báo đã đọc: user_id={}, all={}, notification_id={}, updated_count={}",
                userId, request.markAll(), request.notificationId(), updatedCount);
        return new MarkNotificationsReadResponse(updatedCount);
    }

    private Long getAuthenticatedUserIdOrThrow() {
        CurrentUserInfoResponse user = currentUserPort.getUserInfo();
        if (user == null || user.userId() == null || user.userId() <= 0) {
            throw new BusinessException(AuthorizationError.UNAUTHENTICATED);
        }
        return user.userId();
    }

    @Transactional
    public int notifyActiveShops(CreateNotificationCommand command) {
        return notifyUsers(shopDirectoryPort.findActiveShopUserIds(), command);
    }

    @Transactional
    public int notifyActiveBuyers(CreateNotificationCommand command) {
        return notifyUsers(buyerDirectoryPort.findActiveBuyerUserIds(), command);
    }

    @Transactional
    public int notifyActiveAdmins(CreateNotificationCommand command) {
        return notifyUsers(adminDirectoryPort.findActiveAdminUserIds(), command);
    }

    @Transactional
    public int notifyUser(Long userId, CreateNotificationCommand command) {
        return notifyUsers(List.of(userId), command);
    }

    @Transactional
    public int notifyShop(Long shopId, CreateNotificationCommand command) {
        return notifyUsers(List.of(shopId), command);
    }

    @Transactional
    public int deleteUserNotifications(Long userId) {
        return notificationRepositoryPort.deleteAllByUserId(userId);
    }

    @Transactional
    public void notifyShopsOfCreatedOrders(CheckoutSucceededNotification event) {
        Map<Long, List<CheckoutSucceededNotification.ShopOrderCreated>> ordersByShop = new LinkedHashMap<>();
        for (CheckoutSucceededNotification.ShopOrderCreated shopOrder : event.shopOrders()) {
            ordersByShop.computeIfAbsent(shopOrder.shopId(), (Long shopId) -> new ArrayList<>())
                    .add(shopOrder);
        }
        for (Map.Entry<Long, List<CheckoutSucceededNotification.ShopOrderCreated>> entry : ordersByShop.entrySet()) {
            List<Long> orderIds = entry.getValue().stream()
                    .map(CheckoutSucceededNotification.ShopOrderCreated::orderId)
                    .toList();
            String orderNumbers = orderIds.stream().map(orderId -> "#" + orderId)
                    .collect(Collectors.joining(", "));
            notifyShop(entry.getKey(), new CreateNotificationCommand(
                    event.eventId(),
                    Constant.NEW_ORDER_RECEIVED_NOTIFICATION_TYPE,
                    "Bạn có đơn hàng mới",
                    "Đơn hàng %s đã được tạo thành công.".formatted(orderNumbers),
                    Constant.ORDER_REFERENCE,
                    orderIds.get(0),
                    event.occurredAt().toLocalDateTime()
            ));
        }
    }

    @Transactional
    public void notifyOrderStatusChanged(OrderStatusChangedNotification event) {
        if (event.buyerId() == null) {
            return;
        }
        String title = switch (event.status()) {
            case "PENDING_PICKUP" -> "Shop đã xác nhận đơn hàng #%d".formatted(event.orderId());
            case "SHIPPING" -> "Đơn hàng #%d đang được giao".formatted(event.orderId());
            case "DONE" -> "Đơn hàng #%d đã giao thành công".formatted(event.orderId());
            default -> throw new IllegalArgumentException("Trạng thái đơn không hỗ trợ thông báo: " + event.status());
        };
        String content = switch (event.status()) {
            case "PENDING_PICKUP" -> "Shop %s đã xác nhận và đang chuẩn bị đơn hàng của bạn.".formatted(event.shopName());
            case "SHIPPING" -> "Shop %s đã giao đơn hàng cho đơn vị vận chuyển.".formatted(event.shopName());
            case "DONE" -> "Đơn hàng của bạn đã được giao thành công.";
            default -> throw new IllegalArgumentException("Trạng thái đơn không hỗ trợ thông báo: " + event.status());
        };
        notifyUser(event.buyerId(), new CreateNotificationCommand(
                event.eventId(),
                Constant.ORDER_STATUS_CHANGED_NOTIFICATION_TYPE,
                title,
                content,
                Constant.ORDER_REFERENCE,
                event.orderId(),
                event.changedAt().toLocalDateTime()
        ));
    }

    // Kafka có thể gửi lại event; bỏ qua người đã nhận để không tạo trùng hoặc vi phạm unique key.
    private int notifyUsers(Collection<Long> userIds, CreateNotificationCommand command) {
        Set<Long> notifiedUserIds = notificationRepositoryPort.findNotifiedUserIds(command.eventId());
        List<Long> recipients = userIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        List<Notification> notifications = recipients.stream()
                .filter((Long userId) -> !notifiedUserIds.contains(userId))
                .map(userId -> Notification.create(userId, command.eventId(), command.type(), command.title(),
                        command.content(), command.referenceType(), command.referenceId(), command.occurredAt()))
                .toList();
        if (notifications.isEmpty()) {
            if (recipients.isEmpty()) {
                log.info("Không có người nhận thông báo: event_id={}, type={}", command.eventId(), command.type());
            } else {
                log.info("Thông báo đã được phát cho tất cả người nhận, bỏ qua phát lại: event_id={}, type={}",
                        command.eventId(), command.type());
            }
            return 0;
        }
        List<Notification> saved = notificationRepositoryPort.saveAll(notifications);
        for (Notification notification : saved) {
            notificationStreamPort.publishAfterCommit(Constant.USER_STREAM_KEY_PREFIX + notification.getUserId(),
                    new SseEventResponse<>(Constant.NOTIFICATION_CREATED_SSE_EVENT, notification.getEventId(),
                            NotificationResponse.from(notification, clock.getZone())));
        }
        log.info("Tạo thông báo thành công: event_id={}, type={}, recipient_count={}",
                command.eventId(), command.type(), saved.size());
        return saved.size();
    }
}
