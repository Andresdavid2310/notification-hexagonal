package com.exercise.notification.infrastructure.adapter.in.rest;

import com.exercise.notification.application.port.in.CreateUserUseCase;
import com.exercise.notification.application.port.in.GetUsersUseCase;
import com.example.notification.infrastructure.adapter.in.rest.dto.ApiErrorResponse;
import com.example.notification.infrastructure.adapter.in.rest.dto.CreateUserRequest;
import com.exercise.notification.infrastructure.adapter.in.rest.dto.UserResponse;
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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Usuarios", description = "Operaciones para registrar y consultar usuarios")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final GetUsersUseCase getUsersUseCase;

    public UserController(CreateUserUseCase createUserUseCase, GetUsersUseCase getUsersUseCase) {
        this.createUserUseCase = createUserUseCase;
        this.getUsersUseCase = getUsersUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear un usuario",
            description = "Registra un usuario que posteriormente podrá recibir notificaciones."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuario creado correctamente",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "La petición contiene datos inválidos",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        return UserResponse.from(createUserUseCase.create(request.name()));
    }

    @GetMapping
    @Operation(
            summary = "Listar usuarios",
            description = "Devuelve todos los usuarios ordenados desde el más reciente."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Listado de usuarios",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = UserResponse.class)))
    )
    public List<UserResponse> findAll() {
        return getUsersUseCase.findAll().stream()
                .map(UserResponse::from)
                .toList();
    }

    @GetMapping("/{userId}")
    @Operation(
            summary = "Consultar un usuario",
            description = "Obtiene un usuario mediante su identificador UUID."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuario encontrado",
                    content = @Content(schema = @Schema(implementation = UserResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "El usuario no existe",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public UserResponse findById(
            @Parameter(description = "Identificador UUID del usuario", required = true)
            @PathVariable UUID userId) {

        return UserResponse.from(getUsersUseCase.findById(userId));
    }
}
