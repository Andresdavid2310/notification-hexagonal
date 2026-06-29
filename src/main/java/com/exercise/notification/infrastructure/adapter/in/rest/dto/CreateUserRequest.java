package com.example.notification.infrastructure.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Datos necesarios para registrar un usuario")
public record CreateUserRequest(
        @Schema(
                description = "Nombre completo del usuario",
                example = "Andrés Benavides",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 120
        )
        @NotBlank(message = "name is required")
        @Size(max = 120, message = "name must contain at most 120 characters")
        String name) {
}
