package com.exercise.notification.application.port.out;

import com.exercise.notification.domain.model.Notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationRepositoryPort {

    Notification save(Notification notification);

    Optional<Notification> findById(UUID notificationId);

    List<Notification> findAllOrderByCreatedAtDesc();

    List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
