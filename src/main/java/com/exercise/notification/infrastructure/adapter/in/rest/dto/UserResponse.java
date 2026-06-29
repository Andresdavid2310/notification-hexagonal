package com.exercise.notification.infrastructure.adapter.in.rest.dto;

import com.exercise.notification.domain.model.User;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Usuario registrado en el sistema")
public record UserResponse(
        @Schema(
                description = "Identificador único del usuario",
                example = "2db7e758-1ec6-453d-8d43-b604ef3ef02c"
        )
        UUID id,

        @Schema(description = "Nombre completo", example = "Andrés Benavides")
        String name,

        @Schema(
                description = "Fecha y hora de creación en formato ISO 8601",
                example = "2026-06-29T12:00:00Z"
        )
        Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getCreatedAt());
    }
}
