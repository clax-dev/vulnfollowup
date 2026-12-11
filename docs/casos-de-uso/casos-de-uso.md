# Casos de uso y diagramas de flujo

Casos de uso implementados en el hito de seguimiento (v0.6). Cada uno tiene su diagrama de flujo con los puntos de decisión, las validaciones y la respuesta HTTP de cada camino. Las imágenes de los diagramas están en `diagramas/` (generadas a partir del código Mermaid de este documento).

**Actores**

| Actor | Rol en el sistema | Puede |
|---|---|---|
| Administrador | `ADMIN` | Todo, incluida la gestión de proveedores |
| Analista | `ANALYST` | Consultar, registrar, editar, valorar, cambiar estados e importar |
| Lector | `VIEWER` | Solo consultar |
| Cliente web / app Android | — | Hablan con la API en nombre del usuario, con su token JWT |

---

## CU1 · Autenticación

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

```mermaid
flowchart TD
    A([Usuario envía usuario y contraseña]) --> B{¿Campos rellenos?}
    B -- No --> E400[400 Bad Request]
    B -- Sí --> C{¿Existe el usuario y la<br/>contraseña coincide con el hash BCrypt?}
    C -- No --> E401[401 Unauthorized<br/>mismo mensaje en los dos casos]
    C -- Sí --> D[Generar JWT: usuario, rol, caducidad 1 h]
    D --> OK[200 OK + token]
    OK --> F([Peticiones siguientes con Bearer token])
    F --> G{¿Token válido y sin caducar?}
    G -- No --> E401b[401 Unauthorized → volver al login]
    G -- Sí --> H{¿El rol tiene permiso<br/>para esta operación?}
    H -- No --> E403[403 Forbidden]
    H -- Sí --> I[Se ejecuta la operación]
```

![CU1](diagramas/cu1-autenticacion.png)

---

## CU2 · Gestión de activos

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

```mermaid
flowchart TD
    A([Alta o edición de un activo]) --> R{¿Rol ADMIN o ANALYST?}
    R -- No --> E403[403 Forbidden]
    R -- Sí --> V{¿Campos válidos?}
    V -- No --> E400[400 Bad Request]
    V -- Sí --> P{¿Proveedor y responsable existen?}
    P -- No --> E404[404 Not Found]
    P -- Sí --> S[Guardar activo]
    S --> OK[201 Created / 200 OK]
    D([Desactivar activo]) --> X[Estado INACTIVE, se conserva el historial]
    X --> N{¿Se le intenta asociar<br/>una vulnerabilidad nueva?}
    N -- Sí --> E400b[400: activo desactivado]
```

![CU2](diagramas/cu2-activos.png)

---

## CU3 · Ciclo de vida de una vulnerabilidad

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

```mermaid
flowchart TD
    A([Registrar vulnerabilidad]) --> B{¿Campos válidos?}
    B -- No --> E400[400 Bad Request]
    B -- Sí --> C{¿Identificador nuevo?}
    C -- No --> E409[409 Conflict]
    C -- Sí --> D{¿Activos existen y activos?}
    D -- No --> E400b[400 Bad Request]
    D -- Sí --> V{¿Trae CVSS?}
    V -- No --> S[Guardar en estado OPEN]
    V -- Sí --> W{¿Versión 3.1/4.0, vector<br/>de esa versión y 0.0 ≤ puntuación ≤ 10.0?}
    W -- No --> E400c[400 Bad Request]
    W -- Sí --> X[Severidad calculada por el servidor]
    X --> S
    S --> OK[201 Created]
    OK --> T([Cambio de estado con version leída])
    T --> U{¿version coincide?}
    U -- No --> E409b[409 Conflict: otro usuario la cambió]
    U -- Sí --> Y{¿Transición permitida?<br/>OPEN→PENDING→RESOLVED→CLOSED<br/>o reabrir a OPEN}
    Y -- No --> E400d[400 Bad Request]
    Y -- Sí --> Z[Nuevo estado, version + 1]
    Z --> OK2[200 OK]
```

![CU3](diagramas/cu3-ciclo-de-vida.png)

---

## CU4 · Importación masiva desde JSON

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

```mermaid
flowchart TD
    A([POST fichero JSON]) --> R{¿Rol ADMIN o ANALYST?}
    R -- No --> E403[403 Forbidden]
    R -- Sí --> B{¿Lista no vacía y ≤ 5.000?}
    B -- No --> E400[400 Bad Request]
    B -- Sí --> C[Registrar trabajo PENDING<br/>en ConcurrentHashMap]
    C --> D[Enviar al ExecutorService]
    D --> OK202[202 Accepted + jobId + Location]
    D -.-> H[Hilo import-worker: RUNNING]
    H --> T[BEGIN transacción]
    T --> V{¿Todos válidos? campos, repetidos,<br/>CVSS y activos}
    V -- No --> RB[ROLLBACK completo]
    V -- Sí --> G[Guardar todas]
    G --> F{¿Algún fallo al guardar?}
    F -- Sí --> RB
    F -- No --> CM[COMMIT]
    CM --> DONE[COMPLETED: n importadas]
    RB --> FAIL[FAILED + informe de errores]
    DONE --> AU[DAO JDBC: registro en audit_logs]
    FAIL --> AU
    Q([GET /api/imports/jobId]) --> S{¿Existe?}
    S -- No --> E404[404 Not Found]
    S -- Sí --> ST[200: estado e informe]
```

![CU4](diagramas/cu4-importacion.png)
