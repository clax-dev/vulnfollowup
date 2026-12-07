# Funcionalidades de la API

Qué puede hacer cada usuario en VulnFollowUp, recurso a recurso. Lo vamos completando a medida que construimos el backend,
y sirve de base para la documentación final del equipo.

- **Del enunciado**: endpoint que aparece en la Tabla 6 (endpoints mínimos).
- **Propuesto**: el enunciado pide la funcionalidad pero no da la ruta; la hemos decidido nosotros y se puede cambiar.

El porqué de cada decisión está en [DECISIONES.md](../DECISIONES.md).

## Reglas comunes

- Todas las peticiones, salvo el login, necesitan un usuario autenticado. Si no lo está: **401**.
- Si el usuario no tiene el rol necesario: **403**. Los roles se comprueban en la capa de seguridad, antes de llegar al controller.
- Si lo que se pide en la URL no existe (`/api/assets/7`): **404**.
- Si un dato del cuerpo de la petición es incorrecto (un campo vacío, o un responsable que no existe): **400**.
- Si la petición choca con lo que ya hay (un CVE repetido, o alguien ha modificado el registro mientras tanto): **409**.
- Todos los errores llegan en el mismo formato, `ProblemDetail` (D-016).

Cómo usar la API paso a paso, con ejemplos: [GUIA_API.md](GUIA_API.md).

| Rol | Resumen |
|---|---|
| ADMIN | Gestiona proveedores. Puede hacer todo lo de ANALYST. |
| ANALYST | Registra y gestiona activos, vulnerabilidades y comentarios. Consulta proveedores. |
| VIEWER | Solo consulta. No modifica nada. |

Los usuarios se cargan con el script SQL; la API no los gestiona de momento (D-007).

## Proveedores TIC

| Funcionalidad | Quién | Endpoint | Origen |
|---|---|---|---|
| Listar proveedores | Todos | `GET /api/providers` | Del enunciado |
| Ver un proveedor | Todos | `GET /api/providers/{id}` | Propuesto |
| Registrar un proveedor | ADMIN | `POST /api/providers` | Del enunciado |
| Editar un proveedor | ADMIN | `PUT /api/providers/{id}` | Propuesto |
| Informe de vulnerabilidades pendientes | Todos | `GET /api/providers/{id}/report` | Del enunciado (pendiente, D-016) |

Reglas:
- Los proveedores no se borran: el enunciado solo pide alta, consulta y edición (apartado 11.5).
- Si algún día se borra uno, la BD deja a sus activos sin proveedor (`ON DELETE SET NULL`).

## Activos

| Funcionalidad | Quién | Endpoint | Origen |
|---|---|---|---|
| Listar activos | Todos | `GET /api/assets` | Del enunciado |
| Ver un activo | Todos | `GET /api/assets/{id}` | Propuesto |
| Registrar un activo | ADMIN, ANALYST | `POST /api/assets` | Propuesto (CU2) |
| Editar un activo | ADMIN, ANALYST | `PUT /api/assets/{id}` | Propuesto |
| Desactivar un activo | ADMIN, ANALYST | `PATCH /api/assets/{id}/deactivate` | Propuesto |

Reglas (D-008):
- Los activos no se borran, se desactivan, para no perder a qué vulnerabilidades afectaban.
- Al crear, si no se indica estado, el activo nace activo.
- Al editar, si no se indica estado, se mantiene el que tenía. Un activo solo se reactiva si se pide expresamente.
- Si el responsable o el proveedor indicados no existen: 400. El proveedor es opcional (activo propio).

## Comentarios y evidencias

| Funcionalidad | Quién | Endpoint | Origen |
|---|---|---|---|
| Ver los comentarios de una vulnerabilidad | Todos | `GET /api/vulnerabilities/{id}/comments` | Propuesto (CU5) |
| Añadir un comentario o evidencia | ADMIN, ANALYST | `POST /api/vulnerabilities/{id}/comments` | Propuesto (CU4) |

Reglas (D-009):
- El autor es siempre el usuario autenticado; el cliente no lo envía.
- Los comentarios no se editan, no se borran y no se ocultan: son la evidencia de cómo se resolvió la vulnerabilidad.
- Si la vulnerabilidad no existe: 404. Si existe y no tiene comentarios: lista vacía.

## Login

| Funcionalidad | Quién | Endpoint | Origen |
|---|---|---|---|
| Iniciar sesión y obtener el token | Todos (sin token) | `POST /api/auth/login` | Del enunciado |

Reglas (D-015):
- Devuelve un JWT que dura 1 hora, junto con el usuario y su rol.
- Si el usuario o la contraseña no son correctos: 401 con el mismo mensaje en los dos casos.

## Vulnerabilidades

| Funcionalidad | Quién | Endpoint | Origen |
|---|---|---|---|
| Listar con filtros | Todos | `GET /api/vulnerabilities` | Del enunciado |
| Ver el detalle | Todos | `GET /api/vulnerabilities/{id}` | Del enunciado |
| Registrar una vulnerabilidad | ADMIN, ANALYST | `POST /api/vulnerabilities` | Del enunciado (CU3) |
| Editar sus datos | ADMIN, ANALYST | `PUT /api/vulnerabilities/{id}` | Propuesto |
| Cambiar el estado | ADMIN, ANALYST | `PATCH /api/vulnerabilities/{id}/status` | Del enunciado |
| Guardar la valoración CVSS | ADMIN, ANALYST | `POST /api/vulnerabilities/{id}/assessment` | Del enunciado |

Reglas:
- Filtros opcionales y combinables: `status`, `severity`, `assetId`, `assigneeId`, `minScore`, `maxScore`. Una puntuación fuera de 0-10 o un mínimo mayor que el máximo: 400. Si se filtra por severidad o puntuación, las vulnerabilidades sin valorar no salen (D-012).
- Un identificador (CVE) repetido: 409. Un activo que no existe o está desactivado: 400 (D-013).
- Editar, cambiar el estado y valorar piden la `version` que el cliente leyó. Si otro usuario la ha cambiado mientras tanto: 409, y no se pierde ningún cambio (D-013, D-014).
- Estados: `OPEN → PENDING_REMEDIATION → RESOLVED → CLOSED`, de uno en uno. Desde RESOLVED o CLOSED se puede reabrir (→ OPEN) y se deja un comentario con el motivo. Cualquier otro salto: 400 (D-011).
- La severidad no la envía el cliente: se calcula a partir de la puntuación. Si el vector no corresponde a la versión CVSS: 400 (D-014).

## Dashboard

| Funcionalidad | Quién | Endpoint | Origen |
|---|---|---|---|
| Resumen de vulnerabilidades | Todos | `GET /api/dashboard/summary` | Del enunciado |

Reglas (D-010): devuelve el total, el recuento por severidad y por estado (con todos los valores, aunque estén a 0) y cuántas siguen sin valorar.

## Pendiente

- Informe de vulnerabilidades pendientes de un proveedor (`GET /api/providers/{id}/report`).
- Importación JSON (en segundo plano) e informe con `ProcessBuilder`.
