# Sistema de notificaciones — Arquitectura Hexagonal + H2

Aplicación de ejemplo construida con **Java 17**, **Spring Boot**, **Spring Data JPA** y **H2 en modo archivo**.

La implementación cubre:

- Creación de usuarios.
- Envío de notificaciones por `EMAIL` y `SMS`.
- Persistencia del historial en H2.
- Consulta del historial general, por usuario y por identificador.
- Extensión mediante nuevos canales sin modificar el servicio principal.
- Documentación OpenAPI 3 y Swagger UI interactiva.
- Pruebas unitarias e integración.

## Arquitectura

```mermaid
flowchart LR
    Client[Cliente REST] -->|adaptador de entrada| Controller[NotificationController]
    Controller -->|puerto de entrada| UseCase[SendNotificationUseCase]
    UseCase --> Service[NotificationService]
    Service -->|puerto de salida| Channel[NotificationChannelPort]
    Service -->|puerto de salida| Repository[NotificationRepositoryPort]
    Channel --> Email[EmailNotificationAdapter]
    Channel --> SMS[SmsNotificationAdapter]
    Repository --> JpaAdapter[NotificationPersistenceAdapter]
    JpaAdapter --> H2[(H2)]
```

## Estructura

```text
src/main/java/com/example/notification
├── application
│   ├── port/in       # Casos de uso
│   ├── port/out      # Contratos con infraestructura
│   └── service       # Orquestación de casos de uso
├── domain
│   ├── exception
│   └── model         # Modelo independiente de frameworks
├── config             # Configuración de OpenAPI y utilidades de Spring
└── infrastructure
    ├── adapter/in/rest
    ├── adapter/out/channel
    └── adapter/out/persistence
```

## Ejecutar

Requisitos:

- JDK 17 o superior.
- Maven 3.6.3 o superior.

Ejecuta la aplicación con:

```bash
mvn spring-boot:run
```

La API queda disponible en `http://localhost:8080`.

## Swagger y documentación OpenAPI

Con la aplicación ejecutándose puedes abrir:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Swagger UI directa: `http://localhost:8080/swagger-ui/index.html`
- Especificación OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- Especificación OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

Swagger UI permite consultar todos los endpoints, revisar los modelos de petición y respuesta, ver los códigos HTTP documentados y ejecutar peticiones mediante **Try it out**.

Flujo recomendado desde Swagger:

1. Ejecutar `POST /api/users` para crear el usuario.
2. Copiar el `id` de la respuesta.
3. Ejecutar `POST /api/notifications` utilizando ese identificador.
4. Consultar el resultado en `GET /api/notifications`.

La configuración está ubicada en:

```text
src/main/java/com/example/notification/config/OpenApiConfiguration.java
src/main/resources/application.yml
```

## Consola H2

- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:file:./data/notificationdb;DB_CLOSE_ON_EXIT=FALSE`
- Usuario: `sa`
- Contraseña: vacía

> La consola H2 se habilita únicamente para este ejercicio de desarrollo.

## Flujo de prueba

### 1. Crear un usuario

```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Andrés Benavides"}'
```

Respuesta de ejemplo:

```json
{
  "id": "2db7e758-1ec6-453d-8d43-b604ef3ef02c",
  "name": "Andrés Benavides",
  "createdAt": "2026-06-29T12:00:00Z"
}
```

### 2. Enviar una notificación por correo

Sustituye `USER_ID` por el identificador obtenido anteriormente.

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId":"USER_ID",
    "channel":"EMAIL",
    "destination":"usuario@example.com",
    "message":"Tu pedido fue enviado"
  }'
```

### 3. Enviar una notificación SMS

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId":"USER_ID",
    "channel":"SMS",
    "destination":"+34600111222",
    "message":"Código de verificación: 491822"
  }'
```

Los adaptadores de EMAIL y SMS son simulados: validan el destino y escriben el envío en el log. Para producción se puede reemplazar su implementación interna por SMTP, SES, Twilio u otro proveedor.

### 4. Consultar historial

```bash
curl http://localhost:8080/api/notifications
```

Por usuario:

```bash
curl "http://localhost:8080/api/notifications?userId=USER_ID"
```

Por identificador:

```bash
curl http://localhost:8080/api/notifications/NOTIFICATION_ID
```

## Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| `POST` | `/api/users` | Crear usuario |
| `GET` | `/api/users` | Listar usuarios |
| `GET` | `/api/users/{id}` | Consultar usuario |
| `POST` | `/api/notifications` | Enviar y registrar una notificación |
| `GET` | `/api/notifications` | Consultar historial |
| `GET` | `/api/notifications?userId={id}` | Historial por usuario |
| `GET` | `/api/notifications/{id}` | Consultar una notificación |

## Agregar un canal nuevo

Para agregar WhatsApp no es necesario modificar `NotificationService`:

```java
@Component
public class WhatsAppNotificationAdapter implements NotificationChannelPort {

    @Override
    public String channel() {
        return "WHATSAPP";
    }

    @Override
    public void send(Notification notification) {
        // Integración con el proveedor de WhatsApp.
    }
}
```

Spring inyectará automáticamente el adaptador en `NotificationChannelRegistry`.

## Ejecutar pruebas

```bash
mvn test
```

## Decisiones importantes

1. El canal se representa como texto normalizado y no como un `enum`. Esto evita modificar el dominio cada vez que se agrega un canal.
2. El dominio no contiene anotaciones JPA. Las entidades JPA y los mapeos están en infraestructura.
3. La notificación se guarda inicialmente como `PENDING`; después se actualiza a `SENT` o `FAILED`.
4. Los errores de entrega quedan registrados en H2 antes de devolver el error HTTP.
