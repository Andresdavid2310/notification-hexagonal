package com.example.notification.infrastructure.adapter.in.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.Map;

@Schema(description = "Respuesta estándar para errores de la API")
public record ApiErrorResponse(
        @Schema(description = "Momento en el que ocurrió el error", example = "2026-06-29T12:00:00Z")
        Instant timestamp,

        @Schema(description = "Código de estado HTTP", example = "400")
        int status,

        @Schema(description = "Descripción estándar del estado HTTP", example = "Bad Request")
        String error,

        @Schema(description = "Descripción del error", example = "Request validation failed")
        String message,

        @Schema(description = "Ruta solicitada", example = "/api/notifications")
        String path,

        @Schema(description = "Errores de validación asociados a cada campo")
        Map<String, String> validationErrors) {
}
