package com.exercise.notification.infrastructure.adapter.in.rest;

import com.exercise.notification.application.port.in.GetNotificationHistoryUseCase;
import com.exercise.notification.application.port.in.SendNotificationUseCase;
import com.exercise.notification.domain.model.Notification;
import com.example.notification.infrastructure.adapter.in.rest.dto.ApiErrorResponse;
import com.example.notification.infrastructure.adapter.in.rest.dto.SendNotificationRequest;
import com.exercise.notification.infrastructure.adapter.in.rest.dto.NotificationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notificaciones", description = "Envío y consulta del historial de notificaciones")
public class NotificationController {

    private final SendNotificationUseCase sendNotificationUseCase;
    private final GetNotificationHistoryUseCase historyUseCase;

    public NotificationController(
            SendNotificationUseCase sendNotificationUseCase,
            GetNotificationHistoryUseCase historyUseCase) {

        this.sendNotificationUseCase = sendNotificationUseCase;
        this.historyUseCase = historyUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Enviar una notificación",
            description = "Registra la notificación, selecciona el adaptador del canal solicitado y ejecuta el envío. "
                    + "Los canales disponibles en este ejercicio son EMAIL y SMS."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Notificación enviada y almacenada",
                    content = @Content(schema = @Schema(implementation = NotificationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Datos inválidos o canal no soportado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "El usuario indicado no existe",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "502",
                    description = "El proveedor del canal no pudo entregar la notificación",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public NotificationResponse send(@Valid @RequestBody SendNotificationRequest request) {
        Notification notification = sendNotificationUseCase.send(
                request.userId(),
                request.channel(),
                request.destination(),
                request.message()
        );

        return NotificationResponse.from(notification);
    }

    @GetMapping
    @Operation(
            summary = "Consultar el historial",
            description = "Devuelve todo el historial o solamente las notificaciones pertenecientes al usuario indicado."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Historial de notificaciones",
                    content = @Content(array = @ArraySchema(
                            schema = @Schema(implementation = NotificationResponse.class)))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "El usuario usado como filtro no existe",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public List<NotificationResponse> findHistory(
            @Parameter(
                    description = "UUID opcional para filtrar el historial por usuario",
                    example = "2db7e758-1ec6-453d-8d43-b604ef3ef02c"
            )
            @RequestParam(required = false) UUID userId) {

        List<Notification> notifications = userId == null
                ? historyUseCase.findAll()
                : historyUseCase.findByUserId(userId);

        return notifications.stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @GetMapping("/{notificationId}")
    @Operation(
            summary = "Consultar una notificación",
            description = "Obtiene el detalle de una notificación mediante su identificador UUID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Notificación encontrada",
                    content = @Content(schema = @Schema(implementation = NotificationResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "La notificación no existe",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public NotificationResponse findById(
            @Parameter(description = "Identificador UUID de la notificación", required = true)
            @PathVariable UUID notificationId) {

        return NotificationResponse.from(historyUseCase.findById(notificationId));
    }
}
