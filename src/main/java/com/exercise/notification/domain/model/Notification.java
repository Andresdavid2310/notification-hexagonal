package com.exercise.notification.domain.model;

import java.time.Instant;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class Notification {

    private final UUID id;
    private final UUID userId;
    private final String channel;
    private final String destination;
    private final String message;
    private final NotificationStatus status;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Instant sentAt;
    private final String errorMessage;

    public Notification(
            UUID id,
            UUID userId,
            String channel,
            String destination,
            String message,
            NotificationStatus status,
            Instant createdAt,
            Instant updatedAt,
            Instant sentAt,
            String errorMessage) {

        this.id = Objects.requireNonNull(id, "Notification id is required");
        this.userId = Objects.requireNonNull(userId, "User id is required");
        this.channel = normalizeChannel(channel);
        this.destination = requireText(destination, "Destination is required");
        this.message = requireText(message, "Message is required");
        this.status = Objects.requireNonNull(status, "Notification status is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Creation date is required");
        this.updatedAt = Objects.requireNonNull(updatedAt, "Update date is required");
        this.sentAt = sentAt;
        this.errorMessage = normalizeNullable(errorMessage);
    }

    public static Notification pending(
            UUID userId,
            String channel,
            String destination,
            String message,
            Instant now) {

        return new Notification(
                UUID.randomUUID(),
                userId,
                channel,
                destination,
                message,
                NotificationStatus.PENDING,
                now,
                now,
                null,
                null
        );
    }

    public Notification markAsSent(Instant now) {
        return new Notification(
                id,
                userId,
                channel,
                destination,
                message,
                NotificationStatus.SENT,
                createdAt,
                now,
                now,
                null
        );
    }

    public Notification markAsFailed(String failureReason, Instant now) {
        return new Notification(
                id,
                userId,
                channel,
                destination,
                message,
                NotificationStatus.FAILED,
                createdAt,
                now,
                null,
                requireText(failureReason, "Failure reason is required")
        );
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getChannel() {
        return channel;
    }

    public String getDestination() {
        return destination;
    }

    public String getMessage() {
        return message;
    }

    public NotificationStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    private static String normalizeChannel(String channel) {
        return requireText(channel, "Channel is required").toUpperCase(Locale.ROOT);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private static String normalizeNullable(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
