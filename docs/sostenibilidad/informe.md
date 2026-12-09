# Informe de sostenibilidad · VulnFollowUp

> Estado: **borrador para la entrega 1**. Incluye el índice, las dos mejoras elegidas y las mediciones del "antes".
> En la entrega 2 se implementan las mejoras y se completa la tabla del "después".

## Índice

1. Introducción y alcance
2. Por qué el software también consume
3. Cómo medimos: el modelo Sustainable Web Design (v4)
4. Situación de partida: mediciones del "antes"
5. Mejora 1: paginación de la API
6. Mejora 2: caché HTTP (ficheros del front y respuestas de la API)
7. Resultados: antes y después *(entrega 2)*
8. Otras buenas prácticas ya aplicadas
9. Relación con los Objetivos de Desarrollo Sostenible
10. Conclusiones y siguientes pasos
11. Fuentes

---

## 1. Introducción y alcance

VulnFollowUp es una plataforma para registrar vulnerabilidades, priorizarlas con CVSS y seguir su ciclo de vida hasta el cierre. Tiene tres partes: una API REST (Spring Boot + PostgreSQL), un cliente web (Ionic React, desplegado en Vercel) y una app Android.

Este informe estudia el **impacto ambiental del uso de la aplicación** y cómo reducirlo con cambios de código medibles. No cubre la fabricación del hardware ni los equipos del equipo de desarrollo.

## 2. Por qué el software también consume

Cada vez que alguien usa la aplicación se mueven datos por tres sitios, y los tres gastan electricidad:

- **El centro de datos**, donde está el servidor que responde.
- **La red**: routers, fibra y antenas por los que viajan los datos.
- **El dispositivo del usuario**, que descarga, descomprime y pinta la página.

Cuantos menos datos se mueven y menos veces se piden, menos energía se gasta. Por eso las dos mejoras de este informe atacan justo eso: **mandar menos datos** (paginación) y **no volver a mandar lo que el usuario ya tiene** (caché).

## 3. Cómo medimos: el modelo Sustainable Web Design (v4)

Usamos el **Sustainable Web Design Model (SWDM) v4**, el método abierto que usan calculadoras como Website Carbon y la librería CO2.js. Estima las emisiones a partir de los datos transferidos:

```
Emisiones (g CO2e) = datos (GB) × intensidad energética (kWh/GB) × intensidad de la red eléctrica (g CO2e/kWh)
```

Valores del modelo (parte operativa):

| Segmento | kWh por GB |
|---|---|
| Centros de datos | 0,055 |
| Redes | 0,059 |
| Dispositivos de usuario | 0,080 |
| **Total** | **0,194** |

Intensidad de la red eléctrica: **494 g CO2e/kWh** (media mundial que usa el modelo por defecto). En España la red es más limpia, así que nuestras cifras son una **estimación por arriba**.

Lo que importa para el informe no es la cifra absoluta, sino **cuánto baja al aplicar cada mejora**, medido siempre igual.

### Herramientas de medición

- **Front (web en Vercel):** la API `Performance` del navegador (`performance.getEntriesByType`), que da para cada fichero los bytes transferidos (`transferSize`), los bytes comprimidos (`encodedBodySize`) y los bytes reales (`decodedBodySize`).
- **API (backend):** el script [`medir-api.mjs`](medir-api.mjs), que hace login, pide el listado 20 veces y apunta bytes y tiempo de cada petición en un CSV.

## 4. Situación de partida: mediciones del "antes"

### 4.1 Front en producción (`https://vulnfollowup.vercel.app`, medido el 09/12/2026)

| Fichero | Tamaño real | Comprimido (Brotli) |
|---|---|---|
| `index-*.js` (la aplicación) | 1.415 KB | 316 KB |
| `index-*.css` (estilos) | 78 KB | 12 KB |
| 2 ficheros JS pequeños | 2 KB | 1,4 KB |
| `index.html` | — | 1,1 KB |
| **Total primera visita** | **≈ 1.497 KB** | **≈ 331 KB** |

Primera visita: 331 KB × 0,194 kWh/GB × 494 g/kWh ≈ **0,032 g CO2e**.

**Visitas siguientes:** Vercel sirve todos los ficheros con `Cache-Control: public, max-age=0, must-revalidate`. Así, el navegador **vuelve a preguntar por cada fichero en cada visita**. El servidor contesta "no ha cambiado" (304) y no reenvía el contenido, pero son **5 peticiones de ida y vuelta** que se podrían ahorrar (≈ 2,6 KB de cabeceras y la espera de la red).

> Hallazgo extra: el JavaScript principal ocupa 1,4 MB porque incluye Ionic completo. Queda anotado como mejora futura (ver apartado 10).

### 4.2 API (`GET /api/vulnerabilities`)

Hoy el listado **devuelve todas las vulnerabilidades de golpe**, sin paginar, y **sin cabeceras de caché**: cada vez que el usuario entra o refresca el panel, se descarga la lista completa aunque no haya cambiado nada.

Medición con los datos de prueba (#18), con el comando `node docs/sostenibilidad/medir-api.mjs antes`:

| Métrica (media de 20 peticiones) | Antes |
|---|---|
| Vulnerabilidades devueltas por petición | *pendiente de medir* |
| Bytes por petición | *pendiente de medir* |
| Tiempo medio de respuesta | *pendiente de medir* |
| Bytes si el usuario refresca sin cambios | *pendiente de medir* |

## 5. Mejora 1: paginación de la API

**Problema:** el panel solo muestra unas pocas vulnerabilidades a la vez, pero la API manda todas. Con 20 vulnerabilidades no se nota; con 2.000 (una empresa mediana), cada visita mueve megas que nadie mira.

**Cambio (entrega 2):**
- Backend: `GET /api/vulnerabilities?page=0&size=20` con `Pageable` de Spring Data, ordenado por severidad. La respuesta incluye el total para saber cuántas páginas hay.
- Front: cargar la primera página y pedir la siguiente al llegar al final de la lista (*scroll infinito* con `IonInfiniteScroll`).

**Qué se espera:** el tamaño de cada respuesta deja de crecer con el número de vulnerabilidades y pasa a ser **constante** (20 elementos).

**Cómo se comprueba:** se repite `medir-api.mjs` con la misma base de datos y se comparan los bytes por petición.

## 6. Mejora 2: caché HTTP

La idea: **si el usuario ya tiene los datos y no han cambiado, no se vuelven a mandar.**

### 6.1 Ficheros del front (`vercel.json`)

Los ficheros de `assets/` llevan un *hash* en el nombre (`index-CN0rk2Ct.js`): si el código cambia, cambia el nombre. Por eso se pueden guardar en caché **para siempre** sin riesgo de servir una versión vieja:

```json
{ "source": "/assets/(.*)", "headers": [{ "key": "Cache-Control", "value": "public, max-age=31536000, immutable" }] }
```

`index.html` se deja como está (siempre se revalida), para que una versión nueva llegue en cuanto se despliega.

**Qué se espera:** en las visitas siguientes, **0 peticiones** por los ficheros JS y CSS (ahora son 4).

### 6.2 Respuestas de la API (ETag)

El backend añade a cada respuesta una **huella** del contenido (cabecera `ETag`). En la siguiente petición, el navegador manda esa huella (`If-None-Match`):

- Si los datos **no han cambiado**, el servidor contesta `304 Not Modified` **sin cuerpo**.
- Si **han cambiado**, contesta `200` con los datos nuevos y la huella nueva.

En Spring se activa con el filtro `ShallowEtagHeaderFilter`.

**Qué se espera:** refrescar el panel sin cambios pasa de descargar la lista entera a unos pocos bytes de cabeceras.

Ahora mismo no ocurre porque Spring Security añade por defecto `Cache-Control: no-cache, no-store` a todas las respuestas. Así el navegador no guarda nada y no puede mandar la huella. Para el listado habrá que cambiarlo, como se explica a continuación.

> Ojo de seguridad: son datos privados detrás de login, así que la API debe usar `Cache-Control: private, no-cache` (el navegador guarda la respuesta pero siempre pregunta antes de usarla) y **nunca** `public`, para que ningún proxy intermedio guarde datos de un usuario.

## 7. Resultados: antes y después *(entrega 2)*

| Métrica | Antes | Después | Reducción |
|---|---|---|---|
| Front: bytes primera visita | 331 KB | | |
| Front: peticiones en visitas siguientes | 5 | | |
| API: bytes por petición del listado | *pendiente* | | |
| API: bytes al refrescar sin cambios | *pendiente* | | |
| Emisiones estimadas por visita (g CO2e) | 0,032 (front) | | |

## 8. Otras buenas prácticas ya aplicadas

- **Compresión Brotli** en Vercel: el JS pasa de 1.415 KB a 316 KB (un 78 % menos).
- **Carga diferida de pantallas** (`lazy()` en React): el formulario y el detalle solo se descargan si se abren.
- **Búsqueda con *debounce*** (300 ms): no se filtra en cada tecla, sino cuando el usuario deja de escribir.
- **Peticiones cancelables** (`AbortController`): si el usuario cambia de filtro rápido, se cancela la petición anterior en vez de dejarla terminar para nada.
- **Tema oscuro** por defecto: en pantallas OLED, los píxeles negros consumen menos.
- **`prefers-reduced-motion`**: si el sistema lo pide, se paran las animaciones (menos trabajo de CPU y GPU, y además es accesibilidad).
- **CI solo cuando toca**: el pipeline solo se ejecuta si cambia `desktop-client/`, así no se gastan minutos de máquina en PRs del backend o de Android.

## 9. Relación con los Objetivos de Desarrollo Sostenible

- **ODS 9 (Industria, innovación e infraestructura):** una herramienta de ciberseguridad hace más resiliente la infraestructura digital de las empresas.
- **ODS 12 (Producción y consumo responsables):** usar solo los recursos necesarios (datos, peticiones, minutos de CI).
- **ODS 13 (Acción por el clima):** menos datos transferidos, menos energía y menos emisiones.

## 10. Conclusiones y siguientes pasos

- Las dos mejoras atacan las dos fuentes de consumo más claras que hemos encontrado: **datos que se mandan sin que nadie los vea** (paginación) y **datos que se vuelven a mandar sin haber cambiado** (caché).
- Para la entrega 2: implementar las dos mejoras, medir el "después" con las mismas herramientas y completar la tabla del apartado 7.
- Mejora futura: reducir el JavaScript principal (1,4 MB), importando de Ionic solo los componentes y los iconos que se usan, y medir el ahorro igual que las demás.

## 11. Fuentes

- Sustainable Web Design, *Estimating Digital Emissions* (modelo v4): https://sustainablewebdesign.org/estimating-digital-emissions/
- Website Carbon, *How does it work?*: https://www.websitecarbon.com/how-does-it-work
- MDN, *HTTP caching*: https://developer.mozilla.org/en-US/docs/Web/HTTP/Caching
- Naciones Unidas, *Objetivos de Desarrollo Sostenible*: https://www.un.org/sustainabledevelopment/es/
