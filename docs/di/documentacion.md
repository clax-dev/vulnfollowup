# Documentación del progreso: cliente web de VulnFollowUp (Desarrollo de Interfaces)

## Resumen
Cliente web en `desktop-client/` con Ionic React 9, React 19, TypeScript estricto y Vite, conectado a la API REST del backend.
La estructura sigue la de la práctica LogiTrack React (actividad 12), en la que se basa la actividad 2 individual.

## Avance 1: creación del proyecto
- `ionic start desktop-client blank --type=react --no-git` dentro de la rama `feature/di-setup`. `--no-git` evita crear un repositorio dentro del repositorio del equipo.
- Se mantiene `"strict": true` en `tsconfig.json`, como pide la actividad 2.
- Se eliminan las páginas de ejemplo (`Home`, `ExploreContainer`).

## Avance 2: modelos y servicios (capa de datos)
- `models/`: interfaces que copian los DTOs del backend (`VulnerabilityResponse`, `CvssResponse`, `VulnerabilityCreateRequest`, `LoginResponse`). Si el backend cambia un campo, TypeScript marca todos los usos al compilar.
- `services/api.ts`: única función que hace peticiones (`apiFetch`). Añade `Authorization: Bearer`, construye la URL desde `VITE_API_URL`, convierte las respuestas de error (ProblemDetail) en `ApiError` y, ante un 401, cierra la sesión.
- `services/session.service.ts`: guarda la sesión en `sessionStorage` y lee la caducidad del JWT (D-024).
- `services/auth.service.ts` y `vulnerability.service.ts`: una función por endpoint. Las pantallas nunca usan `fetch` directamente.

## Avance 3: sesión, guard y lógica reutilizable
- `context/`: la sesión vive en un contexto de React (`AuthProvider` + `useAuth`). Escucha el evento de sesión caducada que lanza `api.ts`.
- `routes/ProtectedRoute.tsx`: sin sesión redirige a `/login?returnUrl=…`; sin el rol necesario, a `/unauthorized`. Las páginas se cargan con `lazy()` dentro del guard, así que su código no se descarga sin permiso.
- `hooks/useVulnerabilities.ts`: carga el listado, cancela la petición anterior con `AbortController` y, si el backend responde 409 (bloqueo optimista), recarga la lista.
- `hooks/useDebouncedValue.ts`: el buscador espera 300 ms sin teclear antes de filtrar.

## Avance 4: pantallas y diseño
- Pantallas: login, panel de vulnerabilidades, detalle, alta y acceso denegado.
- Diseño "ciberseguridad" con Tailwind CSS 3 (como la actividad 13): fondo con cuadrícula animada, paneles de cristal, colores por severidad, medidor circular del CVSS y el vector desglosado.
- Accesibilidad (WCAG 2.1 AA): textos con contraste suficiente, `aria-label` en los botones de solo icono, foco visible con teclado, la severidad siempre con texto (no solo color) y animaciones desactivadas con "reducir movimiento".

### Errores detectados y corregidos
- ESLint (`react-hooks`) marcó un `setState` dentro de un `useEffect` en el listado: se cambió a un estado "por petición" (`requestKey`) y el indicador de carga se deduce de él.
- ESLint (`react-refresh`) pidió separar el contexto (`auth-context.ts`) del componente `AuthProvider`, y los estilos por severidad (`severity-style.ts`) del componente `SeverityBadge`.
- El login no funcionaba en local porque faltaba `application-local.properties` en el backend y no había base de datos: se añadió `docker-compose.yml` (D-028).

## Avance 5: CI/CD
- `.github/workflows/frontend.yml`: lint, tests unitarios, auditoría de dependencias y build en cada PR; despliegue en Vercel al llegar a `develop` (preview) y `main` (producción).
- `desktop-client/vercel.json`: reescritura de rutas para la SPA y cabeceras de seguridad.

### Pendiente
- ~~Configurar el proyecto en Vercel y los secretos del repositorio~~: hecho el 09/12/2026. El pipeline despliega solo (preview desde `develop`, producción desde `main`) en https://vulnfollowup.vercel.app.
- Febrero: dashboard con gráficos, exportación CSV/PDF, alta de activos (CU2), informe Lighthouse, wireframes formales y despliegue del backend.

## Cómo probarlo
1. Base de datos: `docker compose up -d` en la raíz (con el `.env`).
2. Backend: `cd backend` y `.\mvnw.cmd spring-boot:run`.
3. Front: `cd desktop-client`, `npm install`, `npm run dev` y abrir `http://localhost:5173`.
4. Entrar como `analyst`, crear una vulnerabilidad, abrir el detalle y avanzar su estado. Entrar como `viewer`: no aparece ni el botón de crear ni el de estado, y `/vulnerabilities/new` lleva a "Acceso denegado".
