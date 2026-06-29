package com.exercise.notification.application.port.out;

import com.exercise.notification.domain.model.Notification;

public interface NotificationChannelPort {

    String channel();

    void send(Notification notification);
}
