package com.exercise.notification.application.service;

import com.exercise.notification.application.port.out.NotificationChannelPort;
import com.exercise.notification.domain.exception.UnsupportedNotificationChannelException;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class NotificationChannelRegistry {

    private final Map<String, NotificationChannelPort> channels;

    public NotificationChannelRegistry(List<NotificationChannelPort> adapters) {
        Map<String, NotificationChannelPort> discoveredChannels = new LinkedHashMap<>();

        for (NotificationChannelPort adapter : adapters) {
            String channel = normalize(adapter.channel());
            NotificationChannelPort duplicated = discoveredChannels.putIfAbsent(channel, adapter);

            if (duplicated != null) {
                throw new IllegalStateException("More than one adapter is registered for channel: " + channel);
            }
        }

        this.channels = Map.copyOf(discoveredChannels);
    }

    public NotificationChannelPort getRequired(String channel) {
        String normalizedChannel = normalize(channel);
        NotificationChannelPort adapter = channels.get(normalizedChannel);

        if (adapter == null) {
            throw new UnsupportedNotificationChannelException(normalizedChannel);
        }

        return adapter;
    }

    private static String normalize(String channel) {
        if (channel == null || channel.isBlank()) {
            throw new UnsupportedNotificationChannelException(String.valueOf(channel));
        }
        return channel.trim().toUpperCase(Locale.ROOT);
    }
}
