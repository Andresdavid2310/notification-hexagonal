package com.exercise.notification.infrastructure.adapter.out.persistence;

import com.exercise.notification.application.port.out.NotificationRepositoryPort;
import com.exercise.notification.domain.exception.UserNotFoundException;
import com.exercise.notification.domain.model.Notification;
import com.exercise.notification.infrastructure.adapter.out.persistence.entity.UserJpaEntity;
import com.exercise.notification.infrastructure.adapter.out.persistence.mapper.NotificationPersistenceMapper;
import com.exercise.notification.infrastructure.adapter.out.persistence.repository.SpringDataNotificationRepository;
import com.exercise.notification.infrastructure.adapter.out.persistence.repository.SpringDataUserRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class NotificationPersistenceAdapter implements NotificationRepositoryPort {

    private final SpringDataNotificationRepository notificationRepository;
    private final SpringDataUserRepository userRepository;

    public NotificationPersistenceAdapter(
            SpringDataNotificationRepository notificationRepository,
            SpringDataUserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Notification save(Notification notification) {
        UserJpaEntity user = userRepository.findById(notification.getUserId())
                .orElseThrow(() -> new UserNotFoundException(notification.getUserId()));

        return NotificationPersistenceMapper.toDomain(
                notificationRepository.save(
                        NotificationPersistenceMapper.toEntity(notification, user)
                )
        );
    }

    @Override
    public Optional<Notification> findById(UUID notificationId) {
        return notificationRepository.findById(notificationId)
                .map(NotificationPersistenceMapper::toDomain);
    }

    @Override
    public List<Notification> findAllOrderByCreatedAtDesc() {
        return notificationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(NotificationPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public List<Notification> findByUserIdOrderByCreatedAtDesc(UUID userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(NotificationPersistenceMapper::toDomain)
                .toList();
    }
}
