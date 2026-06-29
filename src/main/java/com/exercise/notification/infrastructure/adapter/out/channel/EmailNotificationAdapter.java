package com.exercise.notification.infrastructure.adapter.out.channel;

import com.exercise.notification.application.port.out.NotificationChannelPort;
import com.exercise.notification.domain.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class EmailNotificationAdapter implements NotificationChannelPort {

    private static final Logger log = LoggerFactory.getLogger(EmailNotificationAdapter.class);

    @Override
    public String channel() {
        return "EMAIL";
    }

    @Override
    public void send(Notification notification) {
        String destination = notification.getDestination();

        if (!looksLikeEmail(destination)) {
            throw new IllegalArgumentException("Invalid email destination: " + destination);
        }

        log.info(
                "SIMULATED EMAIL sent — notificationId: {}, userId: {}, destination: {}, message: {}",
                notification.getId(),
                notification.getUserId(),
                destination,
                notification.getMessage()
        );
    }

    private boolean looksLikeEmail(String value) {
        int atPosition = value.indexOf('@');
        int dotPosition = value.lastIndexOf('.');
        return atPosition > 0 && dotPosition > atPosition + 1 && dotPosition < value.length() - 1;
    }
}
