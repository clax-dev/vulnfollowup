# VulnFollowUp · Cliente web (Desarrollo de Interfaces)

Cliente web de VulnFollowUp hecho con **Ionic React 9 + React 19 + TypeScript + Vite**, con estilos en **Tailwind CSS 3**.
Habla con la API REST del backend (`docs/api/GUIA_API.md`).

## Arrancarlo en local
Requisitos: Node.js 22 y el backend arrancado en `http://localhost:8080` (ver el README de la raíz).

```powershell
npm install
npm run dev        # http://localhost:5173
```

Usuarios de prueba: `admin` / `Admin2026!`, `analyst` / `Analyst2026!`, `viewer` / `Viewer2026!`.

Si el backend está en otra URL, copia `.env.example` a `.env.local` y cambia `VITE_API_URL`.

## Comandos
| Comando | Qué hace |
|---|---|
| `npm run dev` | Servidor de desarrollo con recarga en caliente |
| `npm run build` | Comprueba los tipos y genera la versión de producción en `dist/` |
| `npm run lint` | ESLint + Prettier + tipos de los tests e2e |
| `npm run test:unit` | Tests unitarios (Vitest) |
| `npm run test:e2e` | Tests de extremo a extremo (Playwright) |

## Estructura de `src/`
| Carpeta | Qué contiene | Equivalente en Angular |
|---|---|---|
| `models/` | Interfaces TS que copian los DTOs del backend | `models/*.model.ts` |
| `services/` | Llamadas a la API. `api.ts` es el interceptor (token, URL y errores) | Servicios con `HttpClient` + interceptor |
| `context/` | La sesión del usuario, compartida por toda la app | Servicio `providedIn: 'root'` con signals |
| `hooks/` | Lógica reutilizable con estado (listado, debounce, reducir movimiento) | Lógica del componente o servicio con signals |
| `routes/` | `ProtectedRoute`: guard por sesión y por rol | `CanActivateFn` / `CanMatchFn` |
| `components/` | Piezas reutilizables (tarjeta, insignia, medidor CVSS, cabecera) | Componentes standalone |
| `pages/` | Pantallas: login, listado, detalle, alta y acceso denegado | `pages/` de Ionic |

## Pantallas
- **Login**: `POST /api/auth/login`. Si venías de una ruta protegida, vuelve a ella (`returnUrl`, solo rutas internas).
- **Panel de vulnerabilidades**: contadores por severidad (también filtran), buscador con debounce, filtro por estado y tarjetas ordenadas por puntuación CVSS. ADMIN y ANALYST pueden avanzar el estado y crear.
- **Detalle**: datos, medidor de la puntuación CVSS y el vector desglosado.
- **Nueva vulnerabilidad** (ADMIN y ANALYST): validación por campo y aviso si sales con cambios sin guardar.
- **Acceso denegado**: a donde lleva el guard si el rol no tiene permiso.

## CI/CD
`.github/workflows/frontend.yml`: en cada PR y en cada push a `develop`/`main` instala (`npm ci`), pasa el lint y los tests, audita las dependencias y compila.
Al llegar a `main` (producción) o a `develop` (preview) despliega en **Vercel** si el repositorio tiene los secretos `VERCEL_TOKEN`, `VERCEL_ORG_ID` y `VERCEL_PROJECT_ID`.
Producción: https://vulnfollowup.vercel.app (solo el front; el backend se despliega en la entrega 2).

`vercel.json` redirige todas las rutas a `index.html` (es una SPA) y añade cabeceras de seguridad.

<!-- PR de demostración del CI/CD: no fusionar. -->
