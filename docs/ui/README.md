# UI/UX: wireframes y flujo de navegación

Exportación estática de los prototipos (PNG para verlos y SVG editables). No dependen de ningún servicio externo.

## Cliente web (`web/`)

| Pantalla | Fichero | Endpoints que usa |
|---|---|---|
| Login | `01-login.png` | `POST /api/auth/login` |
| Listado con filtros (escritorio) | `02-listado-escritorio.png` | `GET /api/vulnerabilities?status=&severity=` · `PATCH /api/vulnerabilities/{id}/status` |
| Listado con filtros (móvil) | `03-listado-movil.png` | Los mismos que el listado de escritorio |
| Detalle | `04-detalle.png` | `GET /api/vulnerabilities/{id}` |
| Formulario de alta | `05-formulario.png` | `POST /api/vulnerabilities` |

## App Android (`movil/`)

| Pantalla | Fichero | Endpoints que usa |
|---|---|---|
| Login | `01-login-movil.png` | `POST /api/auth/login` |
| Listado | `02-listado-movil.png` | `GET /api/vulnerabilities` |
| Detalle | `03-detalle-movil.png` | `GET /api/vulnerabilities/{id}` |

## Prototipo en Figma

- [Prototipo navegable de la app móvil](https://www.figma.com/proto/WZsXzVMvAnY1yrpYXThJKL/VulnFollowUp---App-m%C3%B3vil?node-id=2-5&starting-point-node-id=2%3A5&scaling=scale-down): login → listado → detalle (clic en la pantalla para avanzar; en el detalle vuelve atrás).
- [Archivo de diseño](https://www.figma.com/design/WZsXzVMvAnY1yrpYXThJKL/VulnFollowUp---App-m%C3%B3vil) (público, solo lectura).

## Flujo de navegación

```mermaid
flowchart LR
    L[Login] -->|token JWT| P[Panel / listado]
    P -->|pulsar una tarjeta| D[Detalle]
    D -->|volver| P
    P -->|botón + · solo ADMIN y ANALYST| F[Formulario de alta]
    F -->|guardar o cancelar| P
    P -->|cerrar sesión o token caducado 401| L
    X[Ruta sin permiso de rol] -->|403| U[Pantalla de acceso denegado]
```

- Sin sesión, cualquier ruta privada lleva al login y, al entrar, vuelve a la pantalla que se intentaba abrir (solo rutas internas).
- El rol decide qué se ve: un `VIEWER` no ve el botón de alta ni el de cambiar estado, y el servidor lo rechaza igualmente con `403` si lo intenta.

Guía de estilo (colores, contraste WCAG y componentes): [`../di/guia-estilo.md`](../di/guia-estilo.md).
