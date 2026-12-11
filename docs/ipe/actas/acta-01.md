# Acta 01 · 12/11/2026

- Asistentes: Jorge González, Guillermo Prat, Yoel Carretero
- Duración: 30 minutos
- Redacta: Jorge González

## Revisión de lo anterior
- Primera reunión del proyecto. Guille ya había creado el repositorio con la estructura provisional y Spring Boot en el backend, trabajando directamente en la rama principal.

## Avances de cada uno (demo)
- Jorge: guía de organización del equipo y ficheros base del repositorio (plantillas de PR e issues, `CONTRIBUTING.md`, reglas de fin de línea).
- Guille: repositorio creado y proyecto Spring Boot inicial.
- Yoel: revisión del enunciado y de la parte de Android.

## Decisiones tomadas
- **Reparto por módulos:** Guille lleva el backend (Acceso a Datos y Programación de Servicios y Procesos), Yoel la app Android (PMDM) y Jorge el cliente web (Desarrollo de Interfaces). Los tres deben conocer el proyecto entero para la defensa.
- **Flujo de trabajo con ramas:** `main` solo recibe entregas, `develop` es la rama de integración y cada tarea va en su propia rama (`feature/…`, `docs/…`, `chore/…`).
- **Nada entra sin pull request:** cada cambio se revisa antes de fusionarse en `develop`, con *squash and merge* para que cada PR quede como un único commit.
- **Commits con formato convencional** (`feat:`, `fix:`, `docs:`, `chore:`…) y en inglés.
- **Documentación en `docs/`**, organizada por módulo, con un registro de decisiones (`DECISIONES.md`) y una declaración de uso de IA (`USO_IA.md`).
- **Registro de horas** por persona en `docs/ipe/horas/`, una fila por sesión.

## Tareas hasta la próxima reunión
| Tarea | Responsable | Issue | Fecha |
|---|---|---|---|
| Diseño de la base de datos y scripts SQL | Guille | — | 24/11/2026 |
| Elegir la tecnología del cliente web (Angular o React) | Jorge | #4 | 18/11/2026 |
| Estudiar Jetpack Compose y Retrofit para la app | Yoel | #5 | 06/12/2026 |
| Fusionar los PR de organización del repositorio | Todos | #1, #2, #3 | 12/11/2026 |

## Problemas o bloqueos
- El repositorio se empezó sin ramas: se reorganizó con `develop` y ramas por tarea antes de seguir.
