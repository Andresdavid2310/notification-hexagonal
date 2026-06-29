package com.exercise.notification.application.port.in;

import com.exercise.notification.domain.model.Notification;

import java.util.UUID;

public interface SendNotificationUseCase {

    Notification send(UUID userId, String channel, String destination, String message);
}
