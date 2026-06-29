package com.exercise.notification.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class User {

    private final UUID id;
    private final String name;
    private final Instant createdAt;

    public User(UUID id, String name, Instant createdAt) {
        this.id = Objects.requireNonNull(id, "User id is required");
        this.name = requireText(name, "User name is required");
        this.createdAt = Objects.requireNonNull(createdAt, "Creation date is required");
    }

    public static User create(String name, Instant now) {
        return new User(UUID.randomUUID(), name, now);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }
}
