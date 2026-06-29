package com.exercise.notification.infrastructure.adapter.out.persistence.repository;

import com.exercise.notification.infrastructure.adapter.out.persistence.entity.NotificationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataNotificationRepository extends JpaRepository<NotificationJpaEntity, UUID> {

    List<NotificationJpaEntity> findAllByOrderByCreatedAtDesc();

    List<NotificationJpaEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);
}
