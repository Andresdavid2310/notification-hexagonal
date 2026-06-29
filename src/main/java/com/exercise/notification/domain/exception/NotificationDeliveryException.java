package com.exercise.notification.domain.exception;

import java.util.UUID;

public class NotificationDeliveryException extends RuntimeException {

    private final UUID notificationId;

    public NotificationDeliveryException(UUID notificationId, String message, Throwable cause) {
        super(message, cause);
        this.notificationId = notificationId;
    }

    public UUID getNotificationId() {
        return notificationId;
    }
}
