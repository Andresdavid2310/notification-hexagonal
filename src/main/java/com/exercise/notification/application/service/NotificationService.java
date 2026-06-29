package com.exercise.notification.application.service;

import com.exercise.notification.application.port.in.GetNotificationHistoryUseCase;
import com.exercise.notification.application.port.in.SendNotificationUseCase;
import com.exercise.notification.application.port.out.NotificationChannelPort;
import com.exercise.notification.application.port.out.NotificationRepositoryPort;
import com.exercise.notification.application.port.out.UserRepositoryPort;
import com.exercise.notification.domain.exception.NotificationDeliveryException;
import com.exercise.notification.domain.exception.NotificationNotFoundException;
import com.exercise.notification.domain.exception.UserNotFoundException;
import com.exercise.notification.domain.model.Notification;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService implements SendNotificationUseCase, GetNotificationHistoryUseCase {

    private final UserRepositoryPort userRepository;
    private final NotificationRepositoryPort notificationRepository;
    private final NotificationChannelRegistry channelRegistry;
    private final Clock clock;

    public NotificationService(
            UserRepositoryPort userRepository,
            NotificationRepositoryPort notificationRepository,
            NotificationChannelRegistry channelRegistry,
            Clock clock) {

        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.channelRegistry = channelRegistry;
        this.clock = clock;
    }

    @Override
    public Notification send(UUID userId, String channel, String destination, String message) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        NotificationChannelPort channelAdapter = channelRegistry.getRequired(channel);

        Notification pending = Notification.pending(
                userId,
                channel,
                destination,
                message,
                clock.instant()
        );

        pending = notificationRepository.save(pending);

        try {
            channelAdapter.send(pending);
        } catch (RuntimeException exception) {
            String reason = exception.getMessage() == null
                    ? exception.getClass().getSimpleName()
                    : exception.getMessage();

            Notification failed = notificationRepository.save(
                    pending.markAsFailed(reason, clock.instant())
            );

            throw new NotificationDeliveryException(
                    failed.getId(),
                    "Notification delivery failed: " + reason,
                    exception
            );
        }

        return notificationRepository.save(pending.markAsSent(clock.instant()));
    }

    @Override
    public List<Notification> findAll() {
        return notificationRepository.findAllOrderByCreatedAtDesc();
    }

    @Override
    public List<Notification> findByUserId(UUID userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public Notification findById(UUID notificationId) {
        return notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotificationNotFoundException(notificationId));
    }
}
