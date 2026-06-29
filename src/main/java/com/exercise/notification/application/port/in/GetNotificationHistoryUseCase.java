package com.exercise.notification.application.port.in;

import com.exercise.notification.domain.model.Notification;

import java.util.List;
import java.util.UUID;

public interface GetNotificationHistoryUseCase {

    List<Notification> findAll();

    List<Notification> findByUserId(UUID userId);

    Notification findById(UUID notificationId);
}
