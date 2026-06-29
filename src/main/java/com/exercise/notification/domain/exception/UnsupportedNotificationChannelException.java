package com.exercise.notification.domain.exception;

public class UnsupportedNotificationChannelException extends RuntimeException {

    public UnsupportedNotificationChannelException(String channel) {
        super("Unsupported notification channel: " + channel);
    }
}
