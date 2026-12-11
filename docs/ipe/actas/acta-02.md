# Acta 02 · 11/12/2026 · Cierre de la entrega 1 *(revisar en la reunión)*

- Asistentes: Jorge González, Guillermo Prat, Yoel Carretero
- Duración:
- Redacta: Jorge González

## Revisión de lo anterior
- Se cumplió el reparto de la reunión 01. Se añadió la regla de **dos aprobaciones por pull request** (#12).
- Se eligió **React con Ionic** para el cliente web (decisión D-022).

## Avances de cada uno (demo)
- Jorge: cliente web (login, panel, detalle y alta) desplegado en https://vulnfollowup.vercel.app con pipeline de CI/CD en GitHub Actions (#4, #21); Docker Compose para PostgreSQL en local; documentación transversal (sostenibilidad, digitalización, Lean Canvas, DAFO, glosario, BPMN, wireframes y guía de estilo).
- Guille: API REST con servicios, seguridad JWT por roles, bloqueo optimista y gestión de errores (#16).
- Yoel: app Android con login, listado y detalle contra la API (#25).

## Decisiones tomadas
- Despliegue automático del front desde GitHub Actions a Vercel (no desde la integración propia de Vercel), para que nada se publique sin pasar lint, tests y auditoría.
- El backend y la base de datos se despliegan en la entrega 2 (#6).
- Al revisar los requisitos del hito de seguimiento se completa lo que faltaba antes de entregar: importador JSON asíncrono con rollback (#19), API sobre HTTPS con un perfil `ssl` (D-029), colección de Postman en `backend/tests` ejecutada con Newman en el CI, casos de uso con diagramas de flujo, wireframes en `docs/ui` y README técnico en inglés.
- Datos de demostración y test de concurrencia con `@Version` incluidos en la entrega, con CI del backend en GitHub Actions.

## Tareas hasta la próxima reunión
| Tarea | Responsable | Issue | Fecha |
|---|---|---|---|
| Publicar el prototipo móvil en Figma y añadir el enlace al README | Yoel | | Febrero |
| HTTPS por defecto en los clientes web y Android | Jorge, Yoel | | Febrero |
| App Android: filtros, cambio de estado, Room y APK | Yoel | #26 | Febrero |
| Docker Compose completo y secretos fuera de la configuración | Jorge | #6 | Febrero |
| Sostenibilidad: implementar paginación y caché y medir el "después" | | #23 | Febrero |
| Memoria final y ensayo de la defensa | Todos | #24 | Febrero |

## Problemas o bloqueos
-
