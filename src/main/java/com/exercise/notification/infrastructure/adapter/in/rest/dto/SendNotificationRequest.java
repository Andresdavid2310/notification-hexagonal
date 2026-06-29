package com.example.notification.infrastructure.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

@Schema(description = "Solicitud para enviar una notificación")
public record SendNotificationRequest(
        @Schema(
                description = "UUID del usuario destinatario",
                example = "2db7e758-1ec6-453d-8d43-b604ef3ef02c",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        @NotNull(message = "userId is required")
        UUID userId,

        @Schema(
                description = "Canal mediante el cual se enviará la notificación",
                example = "EMAIL",
                allowableValues = {"EMAIL", "SMS"},
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 40
        )
        @NotBlank(message = "channel is required")
        @Size(max = 40, message = "channel must contain at most 40 characters")
        String channel,

        @Schema(
                description = "Dirección de correo o número telefónico según el canal",
                example = "usuario@example.com",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 255
        )
        @NotBlank(message = "destination is required")
        @Size(max = 255, message = "destination must contain at most 255 characters")
        String destination,

        @Schema(
                description = "Contenido de la notificación",
                example = "Tu pedido fue enviado",
                requiredMode = Schema.RequiredMode.REQUIRED,
                maxLength = 1000
        )
        @NotBlank(message = "message is required")
        @Size(max = 1000, message = "message must contain at most 1000 characters")
        String message) {
}
