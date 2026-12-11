# Paquete `dto`

Objetos que viajan entre la API REST y los clientes (DI y PMDM). Son el **contrato** de la API: lo que el cliente puede enviar (`*Request`) y lo que recibe (`*Response`).

Las entidades (`entity/`) nunca salen del backend: el `controller` recibe y devuelve DTOs, y el `service` los convierte a entidades y al revés.

## Por qué existen los DTOs

| Problema si se exponen entidades | Cómo lo evita el DTO |
|---|---|
| **Mass assignment**: el cliente manda campos que no le tocan (`role`, `createdAt`, `assignee`...) | El Request solo trae los campos que ese endpoint permite cambiar |
| **Fuga de datos**: se devuelve el hash de la contraseña o datos internos | El Response solo lleva lo que el cliente necesita ver |
| **Validación mezclada**: las reglas de una operación afectan a otra | Cada Request lleva sus propias anotaciones (`@NotBlank`, `@Size`...) |
| **Acoplamiento**: cambiar la BD rompe la API | La entidad puede cambiar sin tocar el contrato con DI y PMDM |
| **Relaciones LAZY**: serializar una entidad dispara consultas o `LazyInitializationException` | El Response se construye con los datos ya cargados |

## Decisiones de diseño

- **Un DTO por recurso y caso de uso, no uno genérico.** Un `RequestDto` común tendría los campos de todas las entidades, y eso impediría validar y abriría la puerta al mass assignment.
- **No hay un DTO por cada entidad.** `AuditLog` lo escribe el backend y nunca llega desde el cliente, y `Role` no se expone por separado.
- **Create y Update separados solo cuando cambian los campos.** Por ejemplo, `VulnerabilityUpdateRequest` lleva `version` para el bloqueo optimista (`@Version`).
- **`record` de Java.** Son inmutables, Jackson los serializa sin configuración y admiten validación en sus componentes. No admiten herencia, pero aquí no hace falta.
- **Subpaquetes por recurso.** Una petición y su respuesta cambian juntas: si cambia el login, solo se toca `dto/auth`.

### Alternativas descartadas

| Opción | Motivo del descarte |
|---|---|
| Todos los DTOs en `dto/` sin subpaquetes | Con unas 15 o 20 clases cuesta encontrar las cosas |
| `dto/request` + `dto/response` | Junta lo que no tiene relación (Login con Asset) y separa lo que va junto |
| Paquete por funcionalidad (`auth/` con controller, service y dto) | Obligaría a reorganizar todo el proyecto, que está organizado por capas |

## Estructura

```
dto/
├── README.md
├── auth/
│   ├── LoginRequest
│   └── LoginResponse
├── vulnerability/
│   ├── VulnerabilityCreateRequest
│   ├── VulnerabilityUpdateRequest
│   ├── VulnerabilityResponse
│   ├── CvssRequest
│   └── CvssResponse
├── asset/
│   ├── AssetRequest
│   └── AssetResponse
├── provider/
│   ├── ProviderRequest
│   └── ProviderResponse
├── comment/
│   ├── CommentRequest
│   └── CommentResponse
├── user/
│   ├── UserRequest
│   └── UserResponse
└── dashboard/
    └── DashboardSummaryResponse
```

## Qué hay en cada paquete

| Paquete | Endpoint | Contenido |
|---|---|---|
| `auth` | `/api/auth` | Credenciales de entrada y datos de sesión de salida. La respuesta **nunca** incluye la contraseña ni su hash |
| `vulnerability` | `/api/vulnerabilities` | Alta, edición y consulta de vulnerabilidades, y su valoración CVSS (versión, vector, puntuación y severidad, validadas en el service). Los activos afectados van como lista de ids. También se usan en la importación JSON |
| `asset` | `/api/assets` | Alta, edición y consulta de activos |
| `provider` | `/api/providers` | Alta, edición y consulta de proveedores TIC (marco DORA) |
| `comment` | `/api/vulnerabilities/{id}/comments` | Comentarios y evidencias. El autor sale del usuario autenticado, no del cliente |
| `user` | `/api/users` | Alta y consulta de usuarios. La contraseña solo entra en el Request y se guarda con hash |
| `dashboard` | `/api/dashboard/summary` | Solo de lectura: agregaciones (recuento por severidad, por estado...) |

## Convenciones

- Nombre: `<Recurso><Operación>Request` / `<Recurso>Response`.
- Paquetes en minúscula, records `public` (se usan desde `controller` y `service`).
- Los Request llevan la validación y el controller la activa con `@Valid`.
- Ningún DTO lleva contraseñas en claro hacia fuera, tokens completos ni datos que no necesite el cliente.
