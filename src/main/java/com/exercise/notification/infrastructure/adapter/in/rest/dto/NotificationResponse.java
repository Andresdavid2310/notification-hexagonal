package com.exercise.notification.infrastructure.adapter.in.rest.dto;

import com.exercise.notification.domain.model.Notification;
import com.exercise.notification.domain.model.NotificationStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Resultado y estado de una notificación")
public record NotificationResponse(
        @Schema(
                description = "Identificador único de la notificación",
                example = "61f36445-e240-4a52-b7c6-a4cb7e604ae4"
        )
        UUID id,

        @Schema(
                description = "Identificador del usuario destinatario",
                example = "2db7e758-1ec6-453d-8d43-b604ef3ef02c"
        )
        UUID userId,

        @Schema(description = "Canal utilizado", example = "EMAIL")
        String channel,

        @Schema(description = "Destino del envío", example = "usuario@example.com")
        String destination,

        @Schema(description = "Contenido enviado", example = "Tu pedido fue enviado")
        String message,

        @Schema(description = "Estado del procesamiento", example = "SENT")
        NotificationStatus status,

        @Schema(
                description = "Fecha de creación en formato ISO 8601",
                example = "2026-06-29T12:00:00Z"
        )
        Instant createdAt,

        @Schema(
                description = "Fecha de la última actualización",
                example = "2026-06-29T12:00:01Z"
        )
        Instant updatedAt,

        @Schema(
                description = "Fecha de entrega; es nula mientras no haya sido enviada",
                example = "2026-06-29T12:00:01Z",
                nullable = true
        )
        Instant sentAt,

        @Schema(
                description = "Detalle del error; solamente se informa cuando el estado es FAILED",
                example = "Invalid email destination",
                nullable = true
        )
        String errorMessage) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getChannel(),
                notification.getDestination(),
                notification.getMessage(),
                notification.getStatus(),
                notification.getCreatedAt(),
                notification.getUpdatedAt(),
                notification.getSentAt(),
                notification.getErrorMessage()
        );
    }
}
