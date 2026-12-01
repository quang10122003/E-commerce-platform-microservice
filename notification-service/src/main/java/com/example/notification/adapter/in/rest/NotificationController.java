package com.example.notification.adapter.in.rest;

import com.example.common.response.ScrollResponse;
import com.example.notification.adapter.out.sse.SseNotificationStreamAdapter;
import com.example.notification.application.dto.response.NotificationResponse;
import com.example.notification.application.port.in.GetCurrentUserNotificationsUseCase;
import com.example.notification.application.port.in.MarkNotificationsReadUseCase;
import com.example.notification.application.port.in.GetUnreadNotificationCountUseCase;
import com.example.notification.application.dto.response.UnreadNotificationCountResponse;
import com.example.notification.application.dto.request.MarkNotificationsReadRequest;
import com.example.notification.application.dto.response.MarkNotificationsReadResponse;
import jakarta.validation.Valid;
import com.example.notification.application.port.in.CheckCheckoutNotificationAccessUseCase;
import com.example.notification.application.port.in.ResolveNotificationStreamKeyUseCase;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final CheckCheckoutNotificationAccessUseCase checkCheckoutNotificationAccessUseCase;
    private final ResolveNotificationStreamKeyUseCase resolveNotificationStreamKeyUseCase;
    private final SseNotificationStreamAdapter sseNotificationStreamAdapter;
    private final GetCurrentUserNotificationsUseCase getCurrentUserNotificationsUseCase;
    private final MarkNotificationsReadUseCase markNotificationsReadUseCase;
    private final GetUnreadNotificationCountUseCase getUnreadNotificationCountUseCase;

    // Người nhận lấy từ token để không đọc được thông báo của tài khoản khác.
    @GetMapping
    public ResponseEntity<ScrollResponse<NotificationResponse>> getCurrentUserNotifications(
            @RequestParam(required = false) String cursor) {
        return ResponseEntity.ok(getCurrentUserNotificationsUseCase.getCurrentUserNotificationsNewestFirst(cursor));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<UnreadNotificationCountResponse> getUnreadCount() {
        return ResponseEntity.ok(getUnreadNotificationCountUseCase.getCurrentUserUnreadCount());
    }

    @PatchMapping("/read")
    public ResponseEntity<MarkNotificationsReadResponse> markRead(@Valid @RequestBody MarkNotificationsReadRequest request) {
        return ResponseEntity.ok(markNotificationsReadUseCase.markCurrentUserNotificationsRead(request));
    }

    // api đăng ký sse từ fe
    @GetMapping(value = "/checkouts/{checkoutId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> subscribe(@PathVariable @Positive Long checkoutId,
            @RequestHeader(value = "Last-Event-ID", required = false) UUID lastEventId) throws IOException {
        // check quyền đang ký
        checkCheckoutNotificationAccessUseCase.checkAccess(checkoutId);

        return toStreamResponse(sseNotificationStreamAdapter.connect("checkout:" + checkoutId, lastEventId));
    }

    // Lấy người nhận từ token, không nhận userId từ URL để không nghe được thông báo của người khác.
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public ResponseEntity<SseEmitter> subscribeCurrentUser(
            @RequestHeader(value = "Last-Event-ID", required = false) UUID lastEventId) throws IOException {
        String streamKey = resolveNotificationStreamKeyUseCase.resolveCurrentUserStreamKey();
        return toStreamResponse(sseNotificationStreamAdapter.connect(streamKey, lastEventId));
    }

    private ResponseEntity<SseEmitter> toStreamResponse(SseEmitter emitter) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .header("X-Accel-Buffering", "no").body(emitter);
    }
}
