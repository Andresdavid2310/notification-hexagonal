package com.exercise.notification.infrastructure.adapter.out.persistence.mapper;

import com.exercise.notification.domain.model.Notification;
import com.exercise.notification.infrastructure.adapter.out.persistence.entity.NotificationJpaEntity;
import com.exercise.notification.infrastructure.adapter.out.persistence.entity.UserJpaEntity;

public final class NotificationPersistenceMapper {

    private NotificationPersistenceMapper() {
    }

    public static NotificationJpaEntity toEntity(Notification notification, UserJpaEntity user) {
        return new NotificationJpaEntity(
                notification.getId(),
                user,
                notification.getChannel(),
                notification.getDestination(),
                notification.getMessage(),
                notification.getStatus(),
                notification.getCreatedAt(),
                notification.getUpdatedAt(),
                notification.getSentAt(),
                notification.getErrorMessage()
        );
    }

    public static Notification toDomain(NotificationJpaEntity entity) {
        return new Notification(
                entity.getId(),
                entity.getUserId(),
                entity.getChannel(),
                entity.getDestination(),
                entity.getMessage(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt(),
                entity.getSentAt(),
                entity.getErrorMessage()
        );
    }
}
