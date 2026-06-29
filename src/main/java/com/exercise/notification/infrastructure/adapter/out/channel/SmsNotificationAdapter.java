package com.exercise.notification.infrastructure.adapter.out.channel;

import com.exercise.notification.application.port.out.NotificationChannelPort;
import com.exercise.notification.domain.model.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class SmsNotificationAdapter implements NotificationChannelPort {

    private static final Logger log = LoggerFactory.getLogger(SmsNotificationAdapter.class);
    private static final String PHONE_PATTERN = "\\+?[0-9]{7,15}";

    @Override
    public String channel() {
        return "SMS";
    }

    @Override
    public void send(Notification notification) {
        String destination = notification.getDestination();

        if (!destination.matches(PHONE_PATTERN)) {
            throw new IllegalArgumentException("Invalid SMS destination: " + destination);
        }

        log.info(
                "SIMULATED SMS sent — notificationId: {}, userId: {}, destination: {}, message: {}",
                notification.getId(),
                notification.getUserId(),
                destination,
                notification.getMessage()
        );
    }
}
