package com.example.notification.application.service;

import com.example.notification.application.dto.event.CheckoutFailedNotification;
import com.example.notification.application.dto.event.CheckoutSucceededNotification;
import com.example.notification.application.dto.response.CheckoutFailedResponse;
import com.example.notification.application.dto.response.CheckoutSucceededResponse;
import com.example.notification.application.dto.response.SseEventResponse;
import com.example.notification.application.port.in.CheckCheckoutNotificationAccessUseCase;
import com.example.notification.application.port.out.NotificationStreamPort;
import com.example.notification.application.port.out.client.CheckoutAccessPort;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CheckoutNotificationApplicationService implements CheckCheckoutNotificationAccessUseCase {
    private final CheckoutAccessPort checkoutAccessPort;
    private final NotificationStreamPort notificationStreamPort;


    // check quyền sub see của check out
    @Override
    public void checkAccess(Long checkoutId) {
        if (checkoutId == null || checkoutId <= 0) {
            throw new IllegalArgumentException("checkoutId không hợp lệ");
        }
        checkoutAccessPort.checkAccess(checkoutId);
    }

    public void notifyCheckoutSucceeded(CheckoutSucceededNotification event) {
        notificationStreamPort.publish("checkout:" + event.checkoutId(), new SseEventResponse<>(
                CheckoutSucceededNotification.EVENT_TYPE, event.eventId(), CheckoutSucceededResponse.from(event)));
    }

    public void notifyCheckoutFailed(CheckoutFailedNotification event) {
        notificationStreamPort.publish("checkout:" + event.checkoutId(), new SseEventResponse<>(
                CheckoutFailedNotification.EVENT_TYPE, event.eventId(), CheckoutFailedResponse.from(event)));
    }
}
