# Ficheros de ejemplo para el importador (#19)

| Fichero | Para qué sirve |
|---|---|
| `vulnerabilidades.json` | 22 vulnerabilidades correctas. Se importan todas. |
| `vulnerabilidades-con-errores.json` | 7 vulnerabilidades: 1 correcta y 6 con errores. Sirve para la demo del *rollback*: no se guarda ninguna, ni siquiera la correcta, y se devuelve un informe con el error de cada una. |

## Formato

Una lista de objetos con los mismos campos que `POST /api/vulnerabilities`, salvo los activos, que van **por nombre** en vez de por id: un escáner conoce el nombre de la máquina (`web-01`), no el id que tiene en nuestra base de datos. El importador tiene que traducir cada nombre a su id.

```json
{
  "identifier": "VF-2026-101",
  "title": "Sesiones sin caducidad en el portal de RRHH",
  "description": "La sesión del portal no caduca aunque el usuario lleve horas sin actividad.",
  "references": null,
  "targetDate": "2027-01-31",
  "assets": ["portal-rrhh"],
  "cvss": { "cvssVersion": "3.1", "vector": "CVSS:3.1/AV:N/AC:H/PR:N/UI:R/S:U/C:H/I:L/A:N", "score": 5.3 }
}
```

## Errores que contiene `vulnerabilidades-con-errores.json`

| Identificador | Error esperado |
|---|---|
| `VF-2026-201` | Ninguno (es la correcta, pero no se guarda por el *rollback*) |
| `CVE-2021-44228` | Duplicada: ya existe en los datos de demostración |
| `VF-2026-202` | Título vacío |
| `VF-2026-203` | El vector es de CVSS 3.1 pero la versión dice 4.0 |
| `VF-2026-204` | Puntuación 11.5, fuera del rango 0.0 - 10.0 |
| `VF-2026-205` | El activo `servidor-fantasma` no existe |
| `VF-2026-206` | El activo `servidor-antiguo` está desactivado |

Los activos de los ejemplos existen en los datos de demostración (`backend/sql/demo-data.sql`).

## Cómo importar

`POST /api/imports/vulnerabilities` con el contenido del fichero como cuerpo (usuario ADMIN o ANALYST). Responde `202` con un `jobId`, y el resultado se consulta en `GET /api/imports/{jobId}`. Ejemplo con curl en el README de la raíz ("Importing vulnerabilities from JSON").
