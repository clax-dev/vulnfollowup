# Guía de estilo · Cliente web

Reglas visuales del cliente web (`desktop-client/`). Los valores están definidos en `tailwind.config.js` y `src/theme/variables.css`, así que esta guía y el código no se pueden separar.

## Wireframes

Bocetos de baja fidelidad hechos antes del diseño final (solo distribución, sin colores):

| Pantalla | Fichero |
|---|---|
| Login | [01-login.svg](wireframes/01-login.svg) |
| Listado con filtros (escritorio) | [02-listado-escritorio.svg](wireframes/02-listado-escritorio.svg) |
| Listado con filtros (móvil) | [03-listado-movil.svg](wireframes/03-listado-movil.svg) |
| Detalle | [04-detalle.svg](wireframes/04-detalle.svg) |
| Formulario de alta | [05-formulario.svg](wireframes/05-formulario.svg) |

## Principios

1. **Oscuro y sobrio:** es una herramienta de seguridad que se usa durante horas; el fondo oscuro cansa menos la vista.
2. **El color significa algo:** el color fuerte se reserva para la severidad y las acciones principales. Nunca se usa solo para decorar.
3. **El color nunca va solo:** la severidad siempre lleva también su texto ("Crítica", "Alta"…), para quien no distingue colores.
4. **Movimiento que informa:** las animaciones son cortas (150-300 ms), indican que algo responde (hover, carga) y se apagan con `prefers-reduced-motion`.

## Colores

### Base

| Uso | Token | Hex |
|---|---|---|
| Fondo | `cyber-bg` | `#050810` |
| Paneles | `cyber-panel` | `#0b1324` |
| Bordes | `cyber-line` | `#1c2b45` |
| Texto principal | `cyber-text` | `#e2e8f0` |
| Texto secundario | `cyber-muted` | `#94a3b8` |
| Acento principal (enlaces, foco, botón) | `cyber-cyan` | `#22d3ee` |
| Acento secundario (estado correcto) | `cyber-green` | `#34d399` |

### Severidad (CVSS)

| Severidad | Rango CVSS | Token | Hex |
|---|---|---|---|
| Crítica | 9.0 – 10.0 | `sev-critical` | `#ff4d6d` |
| Alta | 7.0 – 8.9 | `sev-high` | `#ff8c42` |
| Media | 4.0 – 6.9 | `sev-medium` | `#facc15` |
| Baja | 0.1 – 3.9 | `sev-low` | `#38bdf8` |
| Ninguna | 0.0 | `sev-none` | `#94a3b8` |

### Contraste (WCAG 2.1, nivel AA)

AA pide un contraste de al menos **4,5:1** para texto normal y **3:1** para texto grande o iconos. Calculado con la fórmula de luminancia relativa de WCAG:

| Color de texto | Sobre fondo `#050810` | Sobre panel `#0b1324` | AA texto normal |
|---|---|---|---|
| Texto principal `#e2e8f0` | 16,24:1 | 15,04:1 | ✅ (también AAA) |
| Texto secundario `#94a3b8` | 7,81:1 | 7,23:1 | ✅ (también AAA) |
| Cian `#22d3ee` | 11,08:1 | 10,26:1 | ✅ |
| Verde `#34d399` | 10,42:1 | 9,64:1 | ✅ |
| Crítica `#ff4d6d` | 6,23:1 | 5,77:1 | ✅ |
| Alta `#ff8c42` | 8,66:1 | 8,02:1 | ✅ |
| Media `#facc15` | 13,08:1 | 12,10:1 | ✅ |
| Baja `#38bdf8` | 9,35:1 | 8,65:1 | ✅ |
| Texto oscuro sobre botón cian | 11,08:1 | — | ✅ |

Todos los colores de severidad superan AA sobre los dos fondos. El más justo es el rojo de "Crítica" (5,77:1 sobre panel), por eso no se oscurece más.

## Tipografía

| Uso | Fuente | Tamaño |
|---|---|---|
| Interfaz | Inter / fuente del sistema (`system-ui`, Segoe UI, Roboto) | 14-16 px |
| Títulos de página | La misma, en negrita | 20-24 px (móvil) · 24-30 px (escritorio) |
| Datos técnicos (CVE, CVSS, vector, roles) | Monoespaciada (`font-mono`) | 12-14 px |

La monoespaciada se reserva para datos técnicos: así un identificador como `CVE-2026-0142` se distingue del texto normal a simple vista.

## Espaciado y forma

- Rejilla de 4 px (la escala de Tailwind): separaciones habituales de 12, 16 y 24 px.
- Bordes redondeados: 12 px en botones y campos, 16 px en paneles.
- Paneles "de cristal" (`.glass`): fondo semitransparente con desenfoque, que deja ver el fondo animado sin perder legibilidad.

## Componentes

| Componente | Dónde | Comportamiento |
|---|---|---|
| Botón principal | Entrar, Guardar, Nueva | Degradado cian a verde, texto oscuro. Hover: brillo. Desactivado: 40 % de opacidad. |
| Botón secundario | Cancelar, Volver | Borde fino y fondo transparente. Hover: el borde pasa a cian. |
| Campo de formulario | Login y alta | `IonInput` con borde. Foco: borde cian. Error: texto rojo debajo y `aria-invalid`. |
| Contador de severidad | Panel | Cuenta hasta su valor al cargar. Funciona como filtro (`aria-pressed`). |
| Etiqueta de severidad | Tarjetas y detalle | Píldora con el color y el texto de la severidad. |
| Tarjeta de vulnerabilidad | Panel | Borde izquierdo del color de la severidad. Hover: se eleva. |
| Indicador CVSS | Detalle | Anillo que se rellena según la puntuación, con el número en el centro (`role="img"` y `aria-label`). |
| Barra lateral / barra inferior | Todas las pantallas privadas | Barra lateral en escritorio (≥ 1024 px) y barra inferior en móvil. |

## Puntos de corte (responsive)

| Ancho | Distribución |
|---|---|
| < 640 px (móvil) | Una columna, barra inferior, contadores en 2 × 2 |
| 640 – 1023 px (tablet) | Tarjetas en 2 columnas, barra inferior |
| ≥ 1024 px (escritorio) | Barra lateral fija, contadores en una fila, tarjetas en 3 columnas (4 en pantallas ≥ 1536 px) |

## Accesibilidad

- Foco de teclado siempre visible (contorno cian de 2 px).
- Todos los botones que solo tienen icono llevan `aria-label`.
- Los mensajes de error se anuncian con `role="alert"`.
- Animaciones desactivadas si el sistema pide reducir el movimiento.
- `lang="es"` en el documento.
