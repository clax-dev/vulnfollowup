# App Android de VulnFollowUp

App móvil (PMDM) en `android-app/`: Kotlin + Jetpack Compose contra la API del backend.
Por qué está hecha así: [DECISIONES.md](../DECISIONES.md), D-018 a D-021.

## Qué hace (entrega del 60 %)

| Pantalla | Endpoint | Qué se ve |
|---|---|---|
| Login | `POST /api/auth/login` | Usuario y contraseña. Guarda el token (1 hora) y entra directo mientras siga vivo |
| Listado | `GET /api/vulnerabilities` | Tarjetas ordenadas de más a menos grave: CVE, título, estado, puntuación y severidad en color |
| Detalle | `GET /api/vulnerabilities/{id}` | Estado, responsable, fechas, activos, valoración CVSS, descripción y referencias |

Todas tienen estado de carga y de error con botón **Reintentar**. Un 401 (token caducado) devuelve al login.

## Cómo arrancarla

1. Arranca el backend siguiendo el [README](../../README.md).
2. Abre la carpeta `android-app/` (no la raíz del repo) en Android Studio o IntelliJ.
   - **Gradle JDK:** 17 o 21 (*Settings → Build Tools → Gradle → Gradle JVM*). Con el JDK 25 del backend Gradle no arranca.
3. Ejecuta en un emulador. Desde el emulador, la API está en `http://10.0.2.2:8080/api/` (`ApiClient.BASE_URL`).
4. Entra con un usuario de prueba del README, por ejemplo `analyst` / `Analyst2026!`.

**Móvil físico:** cambia `BASE_URL` por la IP de tu PC en la red local y añádela a `res/xml/network_security_config.xml`.

## Estructura del código

```
com.intermodular.vulnfollowup.android
├── MainActivity.kt          punto de entrada
├── VulnFollowUpApp.kt       crea la sesión, el cliente de la API y el repositorio
├── data/
│   ├── remote/              Retrofit: endpoints, modelos JSON e interceptor del token
│   ├── SessionManager.kt    token, usuario, rol y caducidad
│   └── VulnerabilityRepository.kt   llama a la API y traduce los errores
└── ui/
    ├── login/ · list/ · detail/     cada pantalla con su ViewModel
    ├── navigation/          rutas entre pantallas
    ├── components/          carga, error y etiqueta de severidad
    └── theme/               colores
```

## Pendiente (febrero)

Filtros del listado, cambio de estado, caché sin conexión con Room y HTTPS.
