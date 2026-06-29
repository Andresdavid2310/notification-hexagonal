package com.exercise.notification.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI notificationOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Notification System API")
                        .version("1.0.0")
                        .description("API REST para crear usuarios, enviar notificaciones y consultar el historial de envíos.")
                        .license(new License()
                                .name("Uso académico")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Entorno local")
                ));
    }
}
