<div class="portada" markdown="1">

# VulnFollowUp

## Memoria del hito de seguimiento (60 %) · v0.6

**Proyecto Intermodular · 2.º DAM · Curso 2026-2027**
Instituto Nebrija de Formación Profesional

| | |
|---|---|
| **Equipo** | Jorge González Gómez · Guillermo Prat Astillero · Yoel Carretero |
| **Repositorio** | https://github.com/clax-dev/vulnfollowup (versión `v0.6` en `main`) |
| **Demo del cliente web** | https://vulnfollowup.vercel.app |
| **Fecha** | 11 de diciembre de 2026 |

</div>

## Índice

1. Introducción y estado del hito
2. Stack tecnológico, versiones e infraestructura
3. Arquitectura y datos
4. Estrategia de concurrencia y seguridad
5. Casos de uso y diagramas de flujo
6. UI/UX: wireframes y navegación
7. Pruebas
8. Avance por módulos
9. Avance de los módulos transversales
10. Declaración de uso de IA
11. Pendiente para la entrega final

## 1. Introducción y estado del hito

Las pymes reciben avisos de vulnerabilidades de muchas fuentes (escáneres, proveedores, boletines) y los gestionan con hojas de cálculo y correos. **VulnFollowUp** los centraliza: registra cada vulnerabilidad, la valora con CVSS, la asigna a un responsable y sigue su ciclo de vida hasta el cierre, con trazabilidad de cada cambio. También gestiona los activos afectados y los proveedores TIC.

**Estado frente a los requisitos del hito:**

| Requisito | Estado | Dónde |
|---|---|---|
| Diagrama ER y scripts reproducibles (`schema.sql`, `data.sql`) | ✅ | `backend/sql/`, `backend/documentacion/diagrama-er.png` |
| Arquitectura por capas (controladores, servicios, repositorios JPA, DAO JDBC, entidades y DTO) | ✅ | `backend/src/main/java/...` |
| Credenciales externalizadas (`.env.example`, `application-local.properties.example`) | ✅ | Raíz y `backend/src/main/resources/` |
| Importación JSON transaccional (≥ 20 vulnerabilidades, rollback completo e informe) | ✅ | `POST /api/imports/vulnerabilities`, `data/` |
| API sobre HTTPS con certificado local | ✅ | Perfil `ssl`, puerto 8443 |
| Login, activos, vulnerabilidades, estados y valoración CVSS | ✅ | `docs/api/GUIA_API.md` |
| RBAC con contraseñas BCrypt (ADMIN, ANALYST, VIEWER) | ✅ | `SecurityConfig` |
| Tarea pesada en segundo plano con `ExecutorService` y recurso compartido protegido | ✅ | Importador, `ImportJobRegistry` |
| Casos de uso con diagramas de flujo | ✅ | Apartado 5, `docs/casos-de-uso/` |
| Colección de Postman (y entorno) en `backend/tests` | ✅ | 33 peticiones, ejecutadas también en el CI |
| Clientes con conexión y login contra la API | ✅ | Web (`desktop-client/`) y Android (`android-app/`) |
| Wireframes exportados en `docs/ui` | ✅ | Web (5 pantallas) y móvil (3 pantallas) |
| Borrador de los transversales | ✅ | Apartado 9 |
| Enlace público de Figma | ✅ | [Prototipo de la app móvil](https://www.figma.com/proto/WZsXzVMvAnY1yrpYXThJKL/VulnFollowUp---App-m%C3%B3vil?node-id=2-5&starting-point-node-id=2%3A5&scaling=scale-down) |

## 2. Stack tecnológico, versiones e infraestructura

### Lenguaje, runtime y dependencias

| Elemento | Versión |
|---|---|
| JDK | **Java 25** (Eclipse Temurin 25, LTS) |
| Gestor de dependencias | **Maven 3.10.0**, a través del Maven Wrapper 3.3.4 (`mvnw`, no hace falta instalar Maven) |

### Framework y librerías del backend

| Módulo | Uso |
|---|---|
| **Spring Boot 4.1.2** | Base de la aplicación (Spring Framework 7) |
| Spring Web MVC | API REST |
| Spring Security | Autenticación, autorización por roles y BCrypt |
| Spring Security OAuth2 Resource Server (Nimbus JOSE + JWT) | Emisión y validación de tokens JWT firmados con HS256 |
| Spring Data JPA (Hibernate ORM) | Entidades, repositorios y consultas con `Specification` |
| Spring JDBC (`JdbcTemplate`) | DAO JDBC del registro de importaciones |
| Jakarta Bean Validation (Hibernate Validator) | Validación de las peticiones y de cada elemento importado |
| Spring Boot DevTools | Recarga en desarrollo (solo local) |

### Persistencia y base de datos

| Elemento | Detalle |
|---|---|
| Motor | **PostgreSQL 16** (imagen `postgres:16-alpine`) |
| Driver JDBC | PostgreSQL JDBC 42.7.14 (gestionado por Spring Boot) |
| Scripts | `backend/sql/schema.sql`, `data.sql` y `demo-data.sql`, ejecutados al arrancar con `spring.sql.init` (se pueden repetir sin duplicar datos). Hibernate solo valida el esquema (`ddl-auto=validate`), no lo crea. |
| XAMPP | No se usa. |

### Infraestructura y despliegue local

| Elemento | Detalle |
|---|---|
| Base de datos | Contenedor Docker con **Docker Compose** (`docker-compose.yml`), puerto 5432, contraseña en `.env` (ignorado por git) |
| Servidor de aplicaciones | **Tomcat 11.0.27 embebido** en Spring Boot, despliegue nativo con `mvnw spring-boot:run` |
| Puertos | 8080 (HTTP, desarrollo de los clientes) · **8443 (HTTPS, perfil `ssl`)** · 5432 (PostgreSQL) · 5173 (cliente web en desarrollo) |
| Certificado SSL | Autofirmado, PKCS12, generado con **keytool** del JDK (`CN=localhost`, SAN `localhost` y `127.0.0.1`) |
| Integración continua | GitHub Actions: CI del backend (tests, arranque en HTTPS y Newman) y CI/CD del cliente web (lint, tests, auditoría, build y despliegue en Vercel) |

### Clientes y pruebas

| Elemento | Versión |
|---|---|
| Cliente web | Ionic React 9, React 19.0, TypeScript 5.9, Vite 8, Tailwind CSS 3.4, Node.js 22 |
| App Android | Kotlin 2.2.0, Jetpack Compose (BOM 2025.06.01), Retrofit 2.11.0, Android Gradle Plugin 8.11.1, minSdk 26, compileSdk 36 |
| Pruebas de la API | Postman (aplicación de escritorio, colección v2.1) y **Newman 6** en el CI |
| Tests del backend | JUnit 5 y Spring Boot Test, contra PostgreSQL real |

## 3. Arquitectura y datos

### Modelo entidad-relación

![Diagrama entidad-relación](../../backend/documentacion/diagrama-er.png)

**Justificación del modelo:**

- **Vulnerabilidad ↔ activo (N:M)** con la tabla `vulnerability_asset`: una vulnerabilidad puede afectar a varios activos y un activo puede tener varias vulnerabilidades.
- **Valoración CVSS (1:1)** en su propia tabla (`cvss_assessments`, con `UNIQUE` sobre la vulnerabilidad): una vulnerabilidad puede no estar valorada todavía, y la valoración guarda su propia historia (primera valoración y revaloración).
- **Coherencia en la base de datos:** `CHECK` de estados permitidos, de versión CVSS (3.1/4.0), de rango de puntuación (0.0-10.0) y de que la severidad corresponde a la puntuación. Aunque un error del código intentara guardar algo incoherente, la base de datos lo rechaza.
- **Proveedor → activos (1:N)**, con criticidad y fecha de revisión del proveedor (proceso de SGE).
- **Usuarios y roles** separados, preparados para añadir más roles. Las contraseñas se guardan con hash BCrypt.
- **Comentarios** inmutables y **registro de auditoría** (`audit_logs`) para la trazabilidad.
- **Columna `version`** en vulnerabilidades para el bloqueo optimista (apartado 4).

### Separación por capas

| Capa | Paquete | Responsabilidad |
|---|---|---|
| Controladores REST | `controller` | Reciben la petición HTTP, validan el formato (`@Valid`) y devuelven el código adecuado. No tienen lógica de negocio. |
| Servicios | `service` | Reglas de negocio y transacciones (`@Transactional`): ciclo de estados, validación CVSS, activos activos, importación. |
| Repositorios JPA | `repository` | Acceso a datos con Spring Data JPA (Hibernate); filtros combinados con `Specification`; listado en dos consultas para evitar el problema N+1. |
| DAO JDBC | `repository/ImportAuditDao` | `JdbcTemplate` para registrar cada importación en `audit_logs`, fuera de la transacción de la importación, para que el registro quede aunque haya rollback. |
| Entidades | `entity` | Mapeo JPA de las tablas. |
| DTO | `dto` | Records de entrada y salida de la API: no se exponen las entidades y cada petición valida solo lo que le corresponde. |
| Configuración | `config`, `security` | Pool de hilos de la importación, seguridad, JWT y CORS. |
| Excepciones | `exception` | `GlobalExceptionHandler` traduce las excepciones a respuestas `ProblemDetail` (400, 401, 403, 404 y 409). |

## 4. Estrategia de concurrencia y seguridad

### Concurrencia

![Esquema de concurrencia](../casos-de-uso/diagramas/concurrencia.png)

**1. Tarea pesada en segundo plano (`ExecutorService`).** La importación JSON no se ejecuta en el hilo de la petición: `POST /api/imports/vulnerabilities` registra el trabajo y responde `202 Accepted` al momento, y un hilo del pool (`import-worker-N`) lo procesa. El pool tiene **2 hilos fijos** (`Executors.newFixedThreadPool`): si llegan muchas importaciones esperan en cola en vez de crear hilos sin límite, que podría agotar la memoria (denegación de servicio). La transacción se abre **dentro del hilo trabajador**, porque una transacción va ligada al hilo que la abre.

**2. Recurso compartido protegido: el registro de trabajos.** `ImportJobRegistry` lo usan a la vez los hilos de Tomcat (crean trabajos y consultan su estado) y los del pool (cambian el estado). Está protegido con:

- `ConcurrentHashMap`: lecturas y escrituras simultáneas sin corromper el mapa. Un `HashMap` normal puede perder datos con escrituras concurrentes.
- `computeIfPresent()`: "leer el estado actual y sustituirlo por el siguiente" se hace de forma **atómica**, sin que otro hilo se cuele entre la lectura y la escritura.
- **Objetos inmutables** (`record ImportJobResponse`): quien consulta nunca ve un trabajo a medio actualizar.
- `AtomicInteger` para numerar los hilos del pool sin repetir nombre.

**3. Actualizaciones perdidas: bloqueo optimista (`@Version`).** Si dos usuarios editan la misma vulnerabilidad a la vez, Hibernate guarda con `UPDATE ... WHERE id = ? AND version = ?`: el segundo no encuentra su versión y recibe un `409 Conflict` en lugar de pisar el cambio del primero. Lo demuestra el test `LostUpdateTest`, con dos hilos sincronizados con una `CyclicBarrier`: sin protección se pierde un cambio sin ningún error, y con `@Version` uno guarda y el otro recibe el conflicto.

**Por qué estos mecanismos y no `synchronized`:** `synchronized` en todos los métodos del registro bloquearía las consultas de estado mientras se actualiza otro trabajo distinto; las estructuras de `java.util.concurrent` permiten más concurrencia. Y para la edición de vulnerabilidades, un bloqueo en memoria no serviría con varias instancias del servidor: la versión en la base de datos sí.

### Seguridad

| Medida | Cómo |
|---|---|
| Contraseñas | Hash **BCrypt**, nunca en texto plano |
| Autenticación | JWT firmado (HS256) con caducidad de 1 hora; secreto en configuración local, nunca en el repositorio |
| Autorización (RBAC) | Reglas en el servidor (`SecurityConfig`): consultas para todos los roles; escritura para ADMIN y ANALYST; proveedores solo ADMIN. Un VIEWER que escribe recibe `403`, y un ANALYST que intenta gestionar proveedores, también. |
| HTTPS | Perfil `ssl`: Tomcat en el puerto 8443 con un almacén PKCS12 (`server.ssl.key-store`). La contraseña está en `application-local.properties` (ignorado) y el `.p12` no se sube (`*.p12` en `.gitignore`). |
| Secretos | `.env.example` y `application-local.properties.example` como plantilla. Los secretos del CI se generan en cada ejecución. |
| Errores | Respuestas `ProblemDetail` sin trazas internas. El login responde lo mismo si el usuario no existe o si la contraseña es incorrecta. |
| Dependencias | Auditoría automática de las dependencias del cliente web en cada pull request. |

**Configuración SSL (`application-ssl.properties`):**

```properties
server.port=8443
server.ssl.enabled=true
server.ssl.key-store=file:certs/vulnfollowup.p12
server.ssl.key-store-type=PKCS12
server.ssl.key-alias=vulnfollowup
server.ssl.key-store-password=${SSL_KEYSTORE_PASSWORD}
```

Se decidió un **perfil** (decisión D-029) para que los clientes en desarrollo (navegador y emulador de Android) sigan usando HTTP en el puerto 8080 hasta que confíen en el certificado. El CI arranca la API con este perfil y pasa toda la colección de Postman contra HTTPS.

## 5. Casos de uso y diagramas de flujo

Casos de uso implementados en el hito de seguimiento (v0.6). Cada uno tiene su diagrama de flujo con los puntos de decisión, las validaciones y la respuesta HTTP de cada camino. Las imágenes de los diagramas están en `diagramas/` (generadas a partir del código Mermaid de este documento).

**Actores**

| Actor | Rol en el sistema | Puede |
|---|---|---|
| Administrador | `ADMIN` | Todo, incluida la gestión de proveedores |
| Analista | `ANALYST` | Consultar, registrar, editar, valorar, cambiar estados e importar |
| Lector | `VIEWER` | Solo consultar |
| Cliente web / app Android | — | Hablan con la API en nombre del usuario, con su token JWT |

### CU1 · Autenticación

| | |
|---|---|
| **Actores** | Administrador, Analista, Lector |
| **Endpoint** | `POST /api/auth/login` |
| **Precondiciones** | El usuario existe en la base de datos, con su contraseña guardada como hash BCrypt. |
| **Postcondiciones** | El cliente tiene un token JWT firmado (HS256) válido durante 1 hora, con el usuario y su rol. |

**Flujo principal**

1. El usuario envía su nombre y su contraseña.
2. La API valida que los dos campos vienen rellenos.
3. Spring Security busca el usuario y compara la contraseña con el hash BCrypt (nunca en texto plano).
4. La API genera un JWT con el usuario, el rol y la caducidad, y lo devuelve (`200`).
5. El cliente guarda el token y lo envía en cada petición: `Authorization: Bearer <token>`.

**Flujos alternativos**

- **2a.** Falta el usuario o la contraseña → `400 Bad Request`.
- **3a.** El usuario no existe o la contraseña no coincide → `401 Unauthorized`, con el mismo mensaje en los dos casos para no revelar qué usuarios existen.
- **5a.** En una petición posterior el token falta, está manipulado o ha caducado → `401`. El cliente web y la app vuelven al login.
- **5b.** El token es válido pero el rol no tiene permiso (por ejemplo, un `VIEWER` que intenta crear) → `403 Forbidden`.

![CU1](../casos-de-uso/diagramas/cu1-autenticacion.png)

<div class="pb"></div>

### CU2 · Gestión de activos

| | |
|---|---|
| **Actores** | Administrador, Analista (alta y edición); Lector (consulta) |
| **Endpoints** | `GET /api/assets`, `GET /api/assets/{id}`, `POST /api/assets`, `PUT /api/assets/{id}`, `PATCH /api/assets/{id}/deactivate` |
| **Precondiciones** | Usuario autenticado. Para escribir: rol `ADMIN` o `ANALYST`. |
| **Postcondiciones** | El activo queda guardado. Si se desactiva, no se borra (conserva su historial), pero ya no se le pueden asociar vulnerabilidades nuevas. |

**Flujo principal (alta)**

1. El analista envía el nombre, el tipo, el entorno y, opcionalmente, el proveedor y el responsable.
2. La API valida los campos y que el proveedor y el responsable existen.
3. Guarda el activo en estado `ACTIVE` y devuelve `201 Created`.

**Flujos alternativos**

- **1a.** El usuario es `VIEWER` → `403`.
- **2a.** Falta un campo obligatorio o es demasiado largo → `400`.
- **2b.** El proveedor o el responsable no existen → `404`.
- **Desactivar:** el activo pasa a `INACTIVE`. Si después se intenta asociarle una vulnerabilidad nueva → `400`.

![CU2](../casos-de-uso/diagramas/cu2-activos.png)

<div class="pb"></div>

### CU3 · Ciclo de vida de una vulnerabilidad

| | |
|---|---|
| **Actores** | Analista, Administrador; Lector (consulta) |
| **Endpoints** | `POST /api/vulnerabilities`, `GET /api/vulnerabilities` (con filtros), `PUT /api/vulnerabilities/{id}`, `PATCH /api/vulnerabilities/{id}/status`, `POST /api/vulnerabilities/{id}/assessment` |
| **Precondiciones** | Usuario `ADMIN` o `ANALYST` para escribir. Los activos que se asocian existen y están activos. |
| **Postcondiciones** | La vulnerabilidad queda en su nuevo estado, con su valoración CVSS coherente y su `version` incrementada. |

**Flujo principal**

1. El analista registra la vulnerabilidad: identificador (CVE o interno), título, descripción, activos y, si la tiene, valoración CVSS.
2. La API valida los campos, que el identificador no exista y que los activos existan y estén activos.
3. **Validación CVSS:** la versión es 3.1 o 4.0, el vector empieza por `CVSS:<versión>/` y la puntuación está entre 0.0 y 10.0. La **severidad la calcula el servidor** a partir de la puntuación (nunca la envía el cliente).
4. Se guarda en estado `OPEN` → `201`.
5. Más adelante avanza por los estados: `OPEN` → `PENDING_REMEDIATION` → `RESOLVED` → `CLOSED`. Desde `RESOLVED` o `CLOSED` se puede reabrir a `OPEN` (con un comentario automático del motivo).
6. Cada cambio envía la `version` que leyó el cliente (bloqueo optimista).

**Flujos alternativos**

- **2a.** Identificador repetido → `409 Conflict`.
- **2b.** Activo inexistente o desactivado → `400`.
- **3a.** CVSS incoherente (versión, vector o puntuación) → `400`.
- **5a.** Transición no permitida (por ejemplo, de `OPEN` a `CLOSED`) → `400`.
- **6a.** La `version` no coincide porque otro usuario la cambió antes → `409 Conflict`. El cliente recarga y vuelve a intentarlo (ver `docs/DEFENSA.md` y `LostUpdateTest`).

![CU3](../casos-de-uso/diagramas/cu3-ciclo-de-vida.png)

<div class="pb"></div>

### CU4 · Importación masiva desde JSON

| | |
|---|---|
| **Actores** | Analista, Administrador |
| **Endpoints** | `POST /api/imports/vulnerabilities` (cuerpo: el contenido del fichero JSON), `GET /api/imports/{jobId}` |
| **Precondiciones** | Usuario `ADMIN` o `ANALYST`. Fichero con el formato de `data/README.md` (activos por nombre). |
| **Postcondiciones** | **O se guardan todas o ninguna.** Siempre queda un informe del resultado y un registro en `audit_logs`. |

**Flujo principal**

1. El analista envía el fichero JSON con la lista de vulnerabilidades.
2. La API comprueba que no está vacío ni supera el máximo (5.000), registra un trabajo `PENDING` y responde **al momento** `202 Accepted` con el `jobId` y la cabecera `Location`.
3. Un hilo del pool de importación (`ExecutorService` de 2 hilos) recoge el trabajo y lo pasa a `RUNNING`.
4. Dentro de **una única transacción**, valida todos los elementos: campos obligatorios, identificadores repetidos (en el fichero y en la base de datos), coherencia CVSS y activos existentes y activos.
5. Si todo es correcto, guarda las vulnerabilidades con el mismo alta del CU3 y confirma la transacción → `COMPLETED`.
6. Se registra el resultado en `audit_logs` con un DAO JDBC, fuera de la transacción.
7. El analista consulta `GET /api/imports/{jobId}` y ve el estado y el número de importadas.

**Flujos alternativos**

- **1a.** El usuario es `VIEWER` → `403`.
- **2a.** Fichero vacío o demasiado grande → `400`.
- **4a.** Hay errores de validación → se lanza `ImportValidationException`, **rollback completo** (no se guarda ninguna, ni siquiera las correctas) y el trabajo queda `FAILED` con un error por cada fallo: posición, identificador y motivo.
- **5a.** Falla el guardado de una a mitad (por ejemplo, otro usuario acaba de registrar ese identificador) → rollback de las ya guardadas y `FAILED`.
- **7a.** El `jobId` no existe → `404`.

![CU4](../casos-de-uso/diagramas/cu4-importacion.png)

## 6. UI/UX: wireframes y navegación

### Flujo de navegación

![Flujo de navegación](../ui/navegacion.png)

| Pantalla | Endpoints de la API |
|---|---|
| Login (web y móvil) | `POST /api/auth/login` |
| Panel / listado | `GET /api/vulnerabilities` con filtros · `PATCH /api/vulnerabilities/{id}/status` |
| Detalle | `GET /api/vulnerabilities/{id}` |
| Formulario de alta | `POST /api/vulnerabilities` |

Sin sesión, cualquier ruta privada lleva al login y, al entrar, se vuelve a la pantalla que se intentaba abrir (solo rutas internas, para evitar redirecciones abiertas). El rol decide qué se ve: un VIEWER no ve el botón de alta, y el servidor lo rechaza igualmente con `403`.

### Cliente web

<div class="grid" markdown="1">

![Login](../ui/web/01-login.png)

![Listado (escritorio)](../ui/web/02-listado-escritorio.png)

![Detalle](../ui/web/04-detalle.png)

![Formulario de alta](../ui/web/05-formulario.png)

</div>

### App Android

<div class="grid3" markdown="1">

![Login móvil](../ui/movil/01-login-movil.png)

![Listado móvil](../ui/movil/02-listado-movil.png)

![Detalle móvil](../ui/movil/03-detalle-movil.png)

</div>

**Prototipo en Figma (público, solo lectura):** [prototipo navegable de la app móvil](https://www.figma.com/proto/WZsXzVMvAnY1yrpYXThJKL/VulnFollowUp---App-m%C3%B3vil?node-id=2-5&starting-point-node-id=2%3A5&scaling=scale-down) (login → listado → detalle). Los wireframes estáticos están en `docs/ui/` y la guía de estilo en `docs/di/guia-estilo.md`.

## 7. Pruebas

| Prueba | Qué comprueba | Dónde |
|---|---|---|
| `LostUpdateTest` | Actualización perdida sin protección y conflicto con `@Version`, con dos hilos | `backend/src/test` |
| `JsonImportIntegrationTest` | Importación de las 22 del fichero correcto, rollback completo con el fichero con errores e informe, y VIEWER sin permiso (`403`) | `backend/src/test` |
| Colección de Postman | 33 peticiones y 48 comprobaciones: login con los 3 roles, `401` y `403`, activos, filtros, validación CVSS, ciclo de estados y bloqueo optimista, e importación con rollback | `backend/tests` |
| CI del backend | En cada pull request: tests, arranque de la API en HTTPS con un certificado temporal y la colección con Newman | `.github/workflows/backend.yml` |
| CI/CD del cliente web | Lint, tests, auditoría de dependencias, build y despliegue en Vercel | `.github/workflows/frontend.yml` |

## 8. Avance por módulos

**Acceso a Datos.** Modelo de 9 tablas con restricciones en la base de datos, JPA con filtros combinados (`Specification`) y listado sin N+1, DAO JDBC, transacciones en todas las escrituras, datos de demostración reproducibles e importación JSON con rollback completo.

**Programación de Servicios y Procesos.** API REST sobre HTTPS, seguridad con JWT y roles, importación en segundo plano con `ExecutorService`, recurso compartido protegido con `java.util.concurrent` y bloqueo optimista demostrado con test. *Pendiente:* `ProcessBuilder` para el informe por proveedor.

**Desarrollo de Interfaces.** Cliente web con login, panel (contadores por severidad, filtros, búsqueda y cambio de estado), detalle con indicador CVSS y formulario con las mismas validaciones que el backend. Rutas protegidas por rol, diseño adaptado a móvil, accesibilidad WCAG 2.1 AA comprobada, wireframes y guía de estilo. Desplegado automáticamente en Vercel. *Pendiente:* dashboard con gráficos y exportación a CSV.

**Programación Multimedia y Dispositivos Móviles.** App nativa en Kotlin con Jetpack Compose: login con el token y su caducidad, listado ordenado por gravedad y detalle con la valoración CVSS, con arquitectura pantalla → ViewModel → repositorio → Retrofit. *Pendiente:* filtros, cambio de estado, caché sin conexión (Room) y APK.

**Sistemas de Gestión Empresarial.** Proceso de gestión de proveedores TIC en BPMN (`docs/sge/`); la base de datos ya guarda la criticidad y la fecha de revisión. *Pendiente:* regla de proveedor en riesgo e informe por proveedor.

## 9. Avance de los módulos transversales

| Módulo | Avance | Dónde |
|---|---|---|
| Sostenibilidad | Informe con el "antes" medido del cliente web publicado y 2 mejoras propuestas (paginación y caché HTTP) | `docs/sostenibilidad/` |
| Digitalización | Índice del informe y diagrama de flujo de datos | `docs/digitalizacion/` |
| IPE II | Lean Canvas, DAFO, actas de reunión y registro de horas | `docs/ipe/` |
| Inglés | README técnico en inglés y glosario de 30 términos | `README.md`, `docs/english/` |

## 10. Declaración de uso de IA

El equipo ha usado asistentes de IA (Claude) como apoyo en el diseño, la programación y la documentación. Cada uso está registrado tarea a tarea en `docs/USO_IA.md`: qué se pidió, qué decidió cada miembro y cómo se comprobó (revisión en los pull requests, tests, CI y pruebas manuales). Las decisiones técnicas y las alternativas descartadas están en `docs/DECISIONES.md`.

## 11. Pendiente para la entrega final

| Módulo | Pendiente |
|---|---|
| AD / despliegue | Docker Compose con todos los servicios, API y base de datos desplegadas y HTTPS por defecto |
| PSP | `ProcessBuilder` para el informe por proveedor; estado de las importaciones persistido en base de datos |
| DI | Dashboard con gráficos, edición completa y exportación a CSV |
| PMDM | Filtros, cambio de estado, Room y APK |
| SGE | Regla de proveedor en riesgo e informe por proveedor |
| Sostenibilidad | Implementar las 2 mejoras y medir el "después" |
| Digitalización, IPE e Inglés | Completar los informes, presupuesto, forma jurídica, *executive summary* y vídeo |
