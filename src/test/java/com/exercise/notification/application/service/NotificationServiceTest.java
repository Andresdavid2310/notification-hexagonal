package com.exercise.notification.application.service;

import com.exercise.notification.application.port.out.NotificationChannelPort;
import com.exercise.notification.application.port.out.NotificationRepositoryPort;
import com.exercise.notification.application.port.out.UserRepositoryPort;
import com.exercise.notification.domain.exception.NotificationDeliveryException;
import com.exercise.notification.domain.exception.UnsupportedNotificationChannelException;
import com.exercise.notification.domain.model.Notification;
import com.exercise.notification.domain.model.NotificationStatus;
import com.exercise.notification.domain.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class NotificationServiceTest {

    private static final Instant NOW = Instant.parse("2026-06-29T10:15:30Z");

    private UserRepositoryPort userRepository;
    private NotificationRepositoryPort notificationRepository;
    private NotificationChannelPort emailChannel;
    private NotificationService service;
    private UUID userId;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepositoryPort.class);
        notificationRepository = mock(NotificationRepositoryPort.class);
        emailChannel = mock(NotificationChannelPort.class);
        userId = UUID.randomUUID();

        when(emailChannel.channel()).thenReturn("EMAIL");
        when(userRepository.findById(userId))
                .thenReturn(Optional.of(new User(userId, "Test User", NOW)));
        when(notificationRepository.save(any(Notification.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        NotificationChannelRegistry registry = new NotificationChannelRegistry(List.of(emailChannel));
        Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);
        service = new NotificationService(userRepository, notificationRepository, registry, clock);
    }

    @Test
    void shouldSendNotificationAndPersistPendingAndSentStates() {
        Notification result = service.send(
                userId,
                "email",
                "test@example.com",
                "Hello"
        );

        assertThat(result.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(result.getChannel()).isEqualTo("EMAIL");
        assertThat(result.getSentAt()).isEqualTo(NOW);

        verify(emailChannel).send(any(Notification.class));
        verify(notificationRepository, times(2)).save(any(Notification.class));

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues())
                .extracting(Notification::getStatus)
                .containsExactly(NotificationStatus.PENDING, NotificationStatus.SENT);
    }

    @Test
    void shouldPersistFailedStateWhenChannelAdapterFails() {
        doThrow(new IllegalStateException("SMTP unavailable"))
                .when(emailChannel).send(any(Notification.class));

        assertThatThrownBy(() -> service.send(
                userId,
                "EMAIL",
                "test@example.com",
                "Hello"
        ))
                .isInstanceOf(NotificationDeliveryException.class)
                .hasMessageContaining("SMTP unavailable");

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository, times(2)).save(captor.capture());

        Notification failed = captor.getAllValues().get(1);
        assertThat(failed.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(failed.getErrorMessage()).isEqualTo("SMTP unavailable");
    }

    @Test
    void shouldRejectUnsupportedChannelWithoutPersistingNotification() {
        assertThatThrownBy(() -> service.send(
                userId,
                "WHATSAPP",
                "+34600111222",
                "Hello"
        ))
                .isInstanceOf(UnsupportedNotificationChannelException.class)
                .hasMessageContaining("WHATSAPP");

        verify(notificationRepository, never()).save(any(Notification.class));
    }
}
