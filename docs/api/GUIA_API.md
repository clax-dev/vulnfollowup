# Guía de la API de VulnFollowUp

Un recorrido rápido: cómo se usa la API y cómo está hecha por dentro.
Quién puede hacer cada cosa está en [FUNCIONALIDADES.md](FUNCIONALIDADES.md), y el porqué de cada decisión en [DECISIONES.md](../DECISIONES.md).

---

## 1. La idea en 30 segundos

El backend es una API REST: los clientes (el de Jorge y la app Android de Yoel) le mandan peticiones HTTP con JSON
y reciben JSON. Nadie toca la base de datos directamente.

```
Cliente DI / Android
      │  HTTP + JSON + token
      ▼
 Seguridad ──── ¿token válido? (si no, 401) · ¿tu rol puede? (si no, 403)
      ▼
 Controller ─── recibe la petición, valida el JSON (@Valid) y llama al service
      ▼
 Service ────── reglas de negocio: estados, CVSS, versiones, activos desactivados...
      ▼
 Repository ─── consultas a la BD (Spring Data JPA)
      ▼
 PostgreSQL
```

Si algo falla en cualquier punto, el **manejador global de errores** lo convierte en una respuesta con su código (400, 404, 409...).

---

## 2. Primeros pasos

**Arrancar el backend:** sigue el [README](../../README.md), sección *Running the backend*. Atento a dos cosas:
el secreto `jwt.secret` en tu `application-local.properties` (sin él no arranca) y los usuarios de prueba.

**La API escucha en** `http://localhost:8080`.

**Si tu cliente es una web** (el de Jorge, en React), arráncala en el puerto `5173`, el de Vite por defecto
(`npm run dev -- --port 5173 --strictPort`), o pide que se añada el tuyo a `cors.allowed-origins` (ver D-017).

---

## 3. Login: conseguir el token

Todo empieza aquí. Es el único endpoint que no pide token.

```http
POST /api/auth/login
Content-Type: application/json

{ "username": "analyst", "password": "Analyst2026!" }
```

Respuesta `200`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "username": "analyst",
  "role": "ANALYST"
}
```

A partir de aquí, **cada petición lleva el token en una cabecera**:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

- El token dura 1 hora (`expiresIn`, en segundos). Después, 401 y vuelta al login.
- `role` sirve para mostrar u ocultar botones. Pero ojo: **el que manda es el backend**. Si un VIEWER intenta crear algo, recibe 403 aunque el botón estuviera visible.

**Probarlo desde PowerShell** (guarda el token en una variable y úsalo después):

```powershell
$t = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/api/auth/login -ContentType "application/json" -Body '{"username":"analyst","password":"Analyst2026!"}').token
curl.exe -i http://localhost:8080/api/dashboard/summary -H "Authorization: Bearer $t"
```

---

## 4. Recorrido por los recursos

Los ejemplos suponen una BD recién creada: los usuarios de prueba tienen los ids 1 (admin), 2 (analyst) y 3 (viewer).

### Proveedores TIC — `/api/providers`

Empresas externas de las que dependen tus activos (marco DORA). Solo ADMIN los crea y edita.

```http
POST /api/providers
{ "business": "CloudPay S.L.", "service": "Pasarela de pagos", "criticality": "HIGH",
  "contract": "CT-2026-01", "contact": "soporte@cloudpay.example", "reviewDate": "2026-11-30" }
```

- `criticality`: `LOW`, `MEDIUM` o `HIGH`. `reviewDate` no puede ser futura.
- Para editar, `PUT /api/providers/{id}` con los mismos campos. No se borran.

### Activos — `/api/assets`

Lo que puede verse afectado por una vulnerabilidad: un servidor, una API, una BD...

```http
POST /api/assets
{ "name": "API de pagos", "type": "API", "environment": "PRODUCCION", "responsibleId": 2, "providerId": 1 }
```

- `providerId` es opcional: sin él, el activo es propio.
- `status` es opcional: al crear, si no se envía, nace `ACTIVE`; al editar, si no se envía, se queda como estaba.
- **No se borran, se desactivan**: `PATCH /api/assets/{id}/deactivate`. Así no se pierde a qué vulnerabilidades afectaban. Un activo desactivado no se puede asociar a vulnerabilidades nuevas.

### Vulnerabilidades — `/api/vulnerabilities`

El corazón de la aplicación.

**Registrar** (la valoración CVSS es opcional):

```http
POST /api/vulnerabilities
{
  "identifier": "CVE-2021-44228",
  "title": "Log4Shell en la API de pagos",
  "description": "Ejecución remota de código en Log4j 2.",
  "assigneeId": 2,
  "assetIds": [1],
  "cvss": { "cvssVersion": "3.1", "vector": "CVSS:3.1/AV:N/AC:L/PR:N/UI:N/S:C/C:H/I:H/A:H", "score": 10.0 }
}
```

Respuesta `201` (resumida):

```json
{ "id": 1, "identifier": "CVE-2021-44228", "status": "OPEN", "version": 0, "assetIds": [1],
  "cvss": { "cvssVersion": "3.1", "score": 10.0, "severity": "CRITICAL", "assessedAt": "...", "reassessedAt": null } }
```

- Nace siempre en `OPEN`. La **severidad no se envía**: el backend la calcula a partir de la puntuación.
- Si el vector no corresponde a la versión (un `CVSS:4.0/...` con `cvssVersion: "3.1"`): 400.
- Un CVE que ya existe: 409.

**Listar con filtros** (todos opcionales y combinables):

```http
GET /api/vulnerabilities?status=OPEN&severity=CRITICAL
GET /api/vulnerabilities?assetId=1&minScore=7.0&maxScore=10.0
```

**Editar: la `version` es obligatoria.** Es el número que te llegó al leer la vulnerabilidad.

```http
PUT /api/vulnerabilities/1
{ "title": "Log4Shell (parche en curso)", "description": "...", "assigneeId": 2, "version": 0 }
```

- Si otro usuario la ha modificado después de que tú la leyeras, tu `version` ya no es la actual: **409** y no se pisa su cambio. Vuelve a pedirla y repite. La respuesta trae la `version` nueva, así puedes seguir editando sin volver a pedirla.
- `assetIds`: si no lo envías, los activos no se tocan; `[]` la deja sin activos; `[1, 3]` sustituye la lista.
- `cvss`: si no lo envías, la valoración no se toca.
- El estado **no** se cambia aquí.

**Cambiar el estado:**

```http
PATCH /api/vulnerabilities/1/status
{ "status": "PENDING_REMEDIATION", "version": 1 }
```

- Camino: `OPEN → PENDING_REMEDIATION → RESOLVED → CLOSED`, de uno en uno. Saltarse un paso: 400.
- **Reabrir:** desde `RESOLVED` o `CLOSED` se puede volver a `OPEN`. Se deja un comentario automático con `reason` (o con un texto por defecto si no lo envías):
  `{ "status": "OPEN", "version": 3, "reason": "El parche no se aplicó en el servidor de respaldo" }`

**Valorar o revalorar el CVSS:**

```http
POST /api/vulnerabilities/1/assessment
{ "cvss": { "cvssVersion": "3.1", "vector": "CVSS:3.1/AV:N/AC:H/PR:N/UI:N/S:U/C:H/I:H/A:H", "score": 8.1 }, "version": 2 }
```

- Si ya tenía valoración, se actualiza: `assessedAt` guarda la primera fecha y `reassessedAt` la de esta revaloración.
- Valorar **sube la `version` de la vulnerabilidad**: quien tenga la ficha abierta con la versión anterior recibirá 409 al guardar.

### Comentarios y evidencias — `/api/vulnerabilities/{id}/comments`

```http
POST /api/vulnerabilities/1/comments
{ "text": "Parche aplicado en producción, pendiente de verificar.", "type": "EVIDENCE" }
```

- `type`: `COMMENT` (nota de seguimiento) o `EVIDENCE` (prueba de remediación).
- El autor es quien ha hecho login: no se envía. Los comentarios no se editan ni se borran.

### Dashboard — `/api/dashboard/summary`

```json
{
  "totalVulnerabilities": 25,
  "totalVulnerabilitiesBySeverity": { "NONE": 0, "LOW": 3, "MEDIUM": 8, "HIGH": 7, "CRITICAL": 4 },
  "totalVulnerabilitiesByStatus": { "OPEN": 10, "PENDING_REMEDIATION": 6, "RESOLVED": 5, "CLOSED": 4 },
  "unassessed": 3
}
```

Siempre salen todas las severidades y estados, aunque estén a 0, para que las gráficas no tengan huecos.
Severidades + `unassessed` = total.

---

## 5. Cuando algo sale mal

Todos los errores llegan con la misma forma (`ProblemDetail`, un estándar):

```json
{ "type": "about:blank", "title": "Conflict", "status": 409,
  "detail": "La vulnerabilidad ha sido modificada por otro usuario. Vuelve a cargarla antes de guardar tus cambios",
  "instance": "/api/vulnerabilities/1" }
```

Si fallan campos del formulario, además se dice cuáles:

```json
{ "status": 400, "detail": "Hay campos con valores no válidos", "errors": { "title": "must not be blank" } }
```

| Código | Qué significa | Ejemplo |
|---|---|---|
| 400 | Un dato está mal | Campo vacío, estado no permitido, vector que no encaja |
| 401 | No sabemos quién eres | Sin token, token caducado, login incorrecto |
| 403 | Tu rol no puede hacer esto | Un VIEWER intentando crear |
| 404 | Lo que pides en la URL no existe | `/api/assets/999` |
| 409 | Choca con lo que ya hay | CVE repetido, `version` antigua |
| 500 | Fallo nuestro | Avísanos con la hora para buscarlo en el log |

---

## 6. Cómo está hecho por dentro (lo que hay en cada paquete)

Cada paquete del backend tiene un `README.txt` con su explicación y sus decisiones. Este es el mapa:

| Paquete | Qué hace | Lo más importante |
|---|---|---|
| `entity/` | Las tablas de la BD como clases Java | Las relaciones (N:M vulnerabilidad-activo, 1:1 con su CVSS) y `@Version` para el bloqueo optimista |
| `repository/` | Las consultas a la BD | Casi todo lo da Spring Data. Los filtros combinados se montan con *Specifications*, y el listado se resuelve en solo 2 consultas, tenga 5 o 500 vulnerabilidades |
| `dto/` | El contrato con los clientes: lo que envían (`Request`) y lo que reciben (`Response`) | Las entidades nunca salen del backend. Cada `Response` tiene un `from()` que la construye a partir de la entidad |
| `service/` | Las reglas de negocio | Estados, cálculo de severidad, versiones (409), activos desactivados, comentario al reabrir. Cada operación es una transacción: si algo falla, no se guarda nada a medias |
| `controller/` | La puerta HTTP | Solo recibe, valida y delega en el service |
| `security/` | Login y permisos | JWT, BCrypt y las reglas por rol, todas juntas en `SecurityConfig` |
| `exception/` | Los errores | Las excepciones propias (404, 400, 409) y el manejador global que las convierte en respuestas |

**El viaje de una petición**, por ejemplo cambiar el estado de una vulnerabilidad:

1. **Seguridad:** valida el token y comprueba que el rol es ADMIN o ANALYST.
2. **`VulnerabilityController`:** valida el JSON y llama a `changeStatus` con el usuario del token.
3. **`VulnerabilityService`:** busca la vulnerabilidad (404 si no existe), compara la `version` (409), comprueba que el salto de estado está permitido (400) y, si es una reapertura, crea el comentario.
4. **Repository:** guarda en la BD. Si algo falla, la transacción se deshace entera.
5. **Respuesta:** `VulnerabilityResponse.from(...)` monta el JSON con la `version` nueva.
