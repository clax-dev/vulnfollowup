# Registro de decisiones técnicas

Cada decisión importante, con las alternativas que descartamos y por qué.
La memoria premia justificar las alternativas descartadas.

> **Aviso para Jorge (cliente DI en React): de momento, arranca tu cliente en el puerto `5173`.**
> El backend solo acepta peticiones del navegador que vengan de `http://localhost:5173` (CORS, ver D-017).
> Lo hemos fijado nosotros para que puedas empezar ya sin esperar a ponernos de acuerdo: 5173 es el puerto
> que usa Vite por defecto al crear un proyecto React. Si ese puerto está ocupado, Vite salta solo al 5174 y el backend
> te rechazaría: arráncalo con `npm run dev -- --port 5173 --strictPort` para que avise en vez de cambiarlo.
> Si necesitas otro puerto, no hay que tocar código: basta con cambiar
> `cors.allowed-origins` en `backend/src/main/resources/application.properties` (admite varios, separados por comas).

## D-001 · Backend con Spring Boot y PostgreSQL
- Fecha: 12/11/2026
- Responsable: Guille
- Contexto: el backend tiene que ser Java, con API REST y base de datos relacional.
- Decisión: Spring Boot 4 (Java 25, Maven) con Spring Data JPA y PostgreSQL.
- Alternativas descartadas y por qué: _(completar)_
- Consecuencias: los tres necesitamos JDK 25 para arrancar el backend en local.

## D-002 · Una valoración CVSS por vulnerabilidad
- Fecha: 24/11/2026
- Responsable: Guille
- Contexto: el enunciado pide guardar la valoración CVSS Base, pero no dice si una o varias por vulnerabilidad.
- Decisión: relación 1:1 en una tabla propia, `cvss_assessments`, con la clave de la vulnerabilidad única.
- Alternativas descartadas y por qué: 1:N con historial; el control de versiones de valoraciones es una ampliación (apartado 15) y obliga a decidir cuál es la vigente.
- Consecuencias: si cambia la valoración se actualiza, y se pierde la anterior.

## D-003 · Proveedor opcional y un responsable por vulnerabilidad
- Fecha: 24/11/2026
- Responsable: Guille
- Contexto: hay que decidir si un activo tiene siempre proveedor y cuántos responsables puede tener una vulnerabilidad.
- Decisión: `assets.proveedor` puede estar vacío, y cada vulnerabilidad tiene como mucho un responsable.
- Alternativas descartadas y por qué: proveedor obligatorio: CU2 no lo pide al registrar un activo, y obligaría a inventarlo para los propios. Varios responsables: el enunciado habla en singular, necesita otra tabla y complica el filtro.
- Consecuencias: un activo puede guardarse sin proveedor; los demás participantes dejan constancia en los comentarios.

## D-004 · Tablas creadas por scripts SQL al arrancar
- Fecha: 24/11/2026
- Responsable: Guille
- Contexto: CU1 pide crear o comprobar la base de datos al preparar el entorno.
- Decisión: Spring ejecuta `schema.sql` y `data.sql` en cada arranque, escritos para poder repetirse; Hibernate solo valida (`ddl-auto=validate`). Los `DROP` van aparte, en `reset.sql`, y se ejecutan a mano.
- Alternativas descartadas y por qué: que Hibernate cree las tablas: el SQL deja de ser nuestro y hay que entregar un script. Flyway: resuelve los cambios de versión, pero añade otra pieza antes de la entrega 1.
- Consecuencias: `IF NOT EXISTS` no modifica tablas existentes: si cambia una columna hay que recrearla. Hay que arrancar desde `backend`.

## D-005 · PostgreSQL local antes que Docker
- Fecha: 24/11/2026
- Responsable: Guille
- Contexto: la #6 pide PostgreSQL en Docker, pero el PC de Guille no tiene Docker ni WSL.
- Decisión: conectar primero con PostgreSQL instalado en local y añadir `docker-compose.yml` después.
- Alternativas descartadas y por qué: instalar Docker antes de empezar: retrasa la conexión. H2: no es PostgreSQL y puede ocultar diferencias.
- Consecuencias: la #6 sigue abierta hasta probar Docker; al cambiar solo se toca la configuración.

## D-006 · Filtros combinados con Specification
- Fecha: 05/12/2026
- Responsable: Guille
- Contexto: el listado de vulnerabilidades se filtra por severidad, estado, activo, responsable y rango CVSS, y cualquier filtro puede venir o no (32 combinaciones).
- Decisión: `JpaSpecificationExecutor` en `VulnerabilityRepository` y una clase `VulnerabilitySpecifications` con una condición por filtro; `filter()` junta solo las que llegan. Severidad y puntuación se filtran con una subconsulta `EXISTS` sobre `CvssAssessment`, porque la relación 1:1 solo está mapeada desde ese lado.
- Alternativas descartadas y por qué: un método `findBy...` por combinación: 32 métodos imposibles de mantener. Una `@Query` con `(:param IS NULL OR ...)`: funciona, pero es una consulta larga y frágil con nulos. Construir el SQL concatenando texto: riesgo de inyección SQL.
- Consecuencias: los nombres de los campos van como texto (`"status"`): un error de escritura falla al ejecutar la consulta, no al compilar. Añadir un filtro nuevo es añadir un método y una línea en `filter()`.

## D-007 · Usuarios solo desde el script SQL, preparado para ampliarlo
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: ningún caso de uso pide crear usuarios desde la aplicación; el CU1 dice que quedan disponibles con la carga inicial.
- Decisión: de momento los usuarios se cargan con el script SQL y la API no los gestiona. Dejamos preparado `AppUserRepository` y los DTOs `UserRequest` y `UserResponse`, para que cuando el cliente lo necesite baste con añadir `UserService` y `UserController` sin tocar lo demás.
- Alternativas descartadas y por qué: hacer ya el CRUD de usuarios; es trabajo que hoy no pide el enunciado y retrasa lo obligatorio.
- Consecuencias: para tener un usuario nuevo hoy hay que añadirlo al script. Ampliarlo después no obliga a cambiar los servicios que ya existen.

## D-008 · Activos: se desactivan, errores 404/400 y estado al editar
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: la Tabla 4 del enunciado pide "crear, editar, desactivar y consultar activos". El cliente manda el responsable y el proveedor como ids, y el estado es opcional en `AssetRequest`.
- Decisión:
  1. Los activos no se borran, se desactivan (`status = INACTIVE`) con una acción propia, `deactivate`, separada de editar.
  2. Si el activo pedido en la URL no existe, 404 (`ResourceNotFoundException`). Si el responsable o el proveedor que llegan en el cuerpo no existen, 400 (`InvalidRequestException`): lo incorrecto es el dato que manda el cliente, no el recurso que pide.
  3. Al editar, si el estado llega vacío se mantiene el que tenía. Un activo solo se reactiva si se pide expresamente. Al crear, si no llega estado, el activo nace ACTIVE: no tenía estado anterior y la columna es NOT NULL.
- Alternativas descartadas y por qué: borrar el activo, porque se perdería a qué vulnerabilidades afectaba. Desactivar solo editando el estado, porque desactivar es una acción con nombre propio en el enunciado. Devolver 404 también para el responsable, porque confunde: el activo sí existe. Volver a ACTIVE al editar sin estado, porque corregir el nombre de un activo desactivado lo reactivaría sin querer.
- Consecuencias: `InvalidRequestException` sirve para cualquier dato incoherente de una petición (también para el rango CVSS de los filtros). Los listados devuelven también los activos inactivos.

## D-009 · Comentarios: inmutables, autor desde el login y 404 coherente
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: CU4 pide añadir evidencias durante la remediación y CU5 consultar qué riesgos se han cerrado y cómo. La seguridad (login y roles) la hará el equipo más adelante.
- Decisión:
  1. El service recibe el `username` del autor como parámetro; el controller lo sacará del usuario autenticado. El service no sabe nada de seguridad.
  2. Los comentarios no se editan, no se borran y no se ocultan: son la documentación de cómo se resolvió cada vulnerabilidad.
  3. Si se piden los comentarios de una vulnerabilidad que no existe, 404, igual que en el resto de la API. Si existe y no tiene comentarios, lista vacía.
- Alternativas descartadas y por qué: leer el usuario dentro del service con `SecurityContextHolder`, porque ata el service a Spring Security y si cambia el login habría que tocarlo. Ocultar comentarios al resolver la vulnerabilidad, porque CU5 necesita esa evidencia, necesitaría una columna nueva y es una ampliación; que haya muchos comentarios se resuelve en el cliente (plegarlos). Devolver lista vacía para no revelar si la vulnerabilidad existe, porque cualquier rol ya puede listar todas las vulnerabilidades: no protege nada y haría la API incoherente.
- Consecuencias: si cambia el mecanismo de login, solo se toca el controller. Ocultar comentarios queda como posible ampliación futura.

## D-010 · Dashboard con todas las severidades y estados, aunque estén a 0
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: el dashboard cuenta las vulnerabilidades por severidad y por estado con un `GROUP BY`, y la BD solo devuelve los grupos que tienen alguna fila. Si no hay ninguna crítica, `CRITICAL` no aparecería en la respuesta.
- Decisión: el service empieza con las cinco severidades y los cuatro estados a 0 (`EnumMap`) y luego los rellena con lo que devuelve la BD. El cliente recibe siempre todas las claves y en el mismo orden.
- Alternativas descartadas y por qué: devolver solo lo que sale de la BD, porque obliga a los clientes (DI y PMDM) a tratar las claves que faltan y su gráfico se podría romper.
- Consecuencias: el contrato del dashboard es fijo. Si mañana se añade una severidad o un estado al enum, aparece sola en la respuesta. Las "sin valorar" se calculan como total menos valoraciones, que solo es correcto mientras la relación sea 1:1 (D-002).

## D-011 · Ciclo de estados de una vulnerabilidad y reapertura
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: el enunciado pide el ciclo mínimo ABIERTA, PENDIENTE DE REMEDIACIÓN, RESUELTA y CERRADA, y un endpoint propio para cambiar el estado (`PATCH /api/vulnerabilities/{id}/status`).
- Decisión:
  1. Camino lineal: `OPEN → PENDING_REMEDIATION → RESOLVED → CLOSED`. Cada estado solo puede pasar al siguiente.
  2. Reapertura: desde RESOLVED o CLOSED se puede volver a OPEN. Al reabrir se crea un comentario con el motivo que escriba el usuario; si no escribe nada, se pone un texto predeterminado que indica que se ha reabierto.
  3. El estado se cambia solo con su endpoint, no al editar. `status` sale de `VulnerabilityUpdateRequest` y se crea `StatusChangeRequest`.
- Alternativas descartadas y por qué: recta estricta sin reapertura, porque si un parche falla habría que registrar otra vulnerabilidad y se perdería su historial. Reabrir solo desde CLOSED, porque una vulnerabilidad RESUELTA cuyo parche falla en la verificación tendría que marcarse como cerrada para poder reabrirla. Cambiar el estado dentro de "editar", porque el estado tiene reglas propias que los demás campos no tienen.
- Consecuencias: cualquier transición fuera de estas se rechaza con 400. El comentario de reapertura deja constancia de por qué la vulnerabilidad vuelve a estar abierta.

## D-012 · Listado de vulnerabilidades en dos consultas
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: la respuesta de una vulnerabilidad lleva sus activos y su valoración CVSS. `Vulnerability` no tiene un campo que apunte a la valoración (solo `CvssAssessment` conoce la relación), y los activos son una relación LAZY. Pedirlos uno a uno en un listado de 50 vulnerabilidades serían 1 + 50 + 50 consultas (problema N+1).
- Decisión:
  1. `VulnerabilityResponse.from(vulnerability, assessment)`: el service busca la valoración y se la pasa, así `from()` sigue sin tocar la BD.
  2. Carga en bloque: los activos llegan en la misma consulta del listado (`@EntityGraph` en `findAll(spec)`) y las valoraciones de todas las vulnerabilidades en una segunda consulta (`findByVulnerabilityIdIn`). En total, dos consultas.
  3. Las valoraciones se guardan en un `Map` por id de vulnerabilidad, para encontrar la de cada una al momento sin recorrer la lista.
  4. El rango de puntuación de los filtros se valida en el service: cada extremo entre 0.0 y 10.0 y el mínimo no mayor que el máximo; si no, 400.
- Alternativas descartadas y por qué: un `VulnerabilityMapper` con acceso al repository, porque añade una clase solo para buscar un dato que el service ya puede pasar. Pedir la valoración y los activos de cada vulnerabilidad por separado, porque el número de consultas crece con el tamaño del listado. Buscar la valoración recorriendo la lista, porque el coste crece con el cuadrado del número de vulnerabilidades.
- Consecuencias: el listado hace siempre dos consultas, tenga 5 o 500 vulnerabilidades. Si el listado crece mucho, el siguiente paso sería paginarlo.

## D-013 · Alta de vulnerabilidades: CVE repetido y activos desactivados
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: el CU3 registra una vulnerabilidad con su identificador, responsable y activos afectados. El identificador es único en la BD.
- Decisión:
  1. Si el identificador ya existe, 409 (`ConflictException`): los datos son correctos, pero chocan con algo que ya existe.
  2. Si dos personas registran el mismo CVE a la vez, el UNIQUE de la BD frena a la segunda; el manejador global de errores convertirá ese fallo también en 409.
  3. Los activos se traen todos en una consulta (`findAllById`). Si alguno no existe, o está desactivado, 400 indicando cuáles.
  4. El responsable es opcional; si llega un id que no existe, 400.
  5. Al editar, un activo que ya estaba asociado puede seguir aunque ahora esté desactivado; solo se rechaza asociar uno desactivado nuevo. Si no, desactivar un activo bloquearía la edición de todas sus vulnerabilidades.
  6. Al editar, el cliente manda la `version` que leyó. Si no coincide con la actual, 409 (bloqueo optimista); Hibernate cubre además el caso de dos guardados en el mismo instante.
- Alternativas descartadas y por qué: responder 400 al CVE repetido, porque no es un dato mal formado sino un choque con lo que ya hay. Confiar solo en la comprobación previa, porque no frena dos altas simultáneas. Permitir asociar activos desactivados, porque un activo retirado no debe recibir vulnerabilidades nuevas.
- Consecuencias: `ConflictException` se reutilizará para el bloqueo optimista al editar (también 409).

## D-014 · Valoración CVSS: severidad calculada, fechas y versión compartida
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: el enunciado pide guardar versión, vector, puntuación, severidad y fecha de valoración, y rechazar valoraciones incoherentes (un vector que no empieza por `CVSS:3.1` siendo de la 3.1, o una severidad Baja con un 9,8). La valoración se puede enviar al crear, al editar o con su propio endpoint (`POST /api/vulnerabilities/{id}/assessment`). Cada vulnerabilidad tiene como mucho una (1:1).
- Decisión:
  1. La severidad la calcula el service a partir de la puntuación; el cliente no la envía. Si el prefijo del vector no coincide con la versión, 400.
  2. Si la vulnerabilidad ya tiene valoración, se revalora (se actualiza la misma fila); si no, se crea.
  3. Dos fechas que no se editan nunca a mano: `fecha_valoracion` (la primera valoración, no cambia) y `fecha_revaloracion` (la última revaloración, NULL si no la hay). La entidad no tiene setters para los datos de la valoración: solo `reassess()`, que cambia los cuatro datos y la fecha a la vez.
  4. La valoración no tiene versión propia: usa la de la vulnerabilidad. Valorar o revalorar sube la `version` de la vulnerabilidad aunque sus campos no cambien (`PESSIMISTIC_FORCE_INCREMENT`), así quien tenga la ficha antigua recibe 409.
  5. El endpoint de valoración recibe `AssessmentRequest` (la valoración y la `version` de la vulnerabilidad); `CvssRequest` no cambia porque también va dentro del alta y la edición, que ya llevan su `version`.
- Alternativas descartadas y por qué: recibir la severidad y comprobar que encaja, porque es un dato redundante que puede llegar incoherente. Guardar un historial con una fila por valoración, porque es una ampliación del apartado 15 del enunciado. Mantener solo la primera fecha, porque mentiría sobre cuándo se hizo la valoración actual. Aceptar que gane el último en valorar, porque deja una condición de carrera conocida. `@Version` propio en la valoración, porque el cliente ve vulnerabilidad y valoración en la misma ficha y podría tener una al día y la otra antigua. `OPTIMISTIC_FORCE_INCREMENT`, porque sube la versión al hacer commit, cuando la respuesta ya está construida, y el cliente recibiría la antigua.
- Consecuencias: se ha corregido un fallo de la edición: si solo cambiaba el CVSS, la versión de la vulnerabilidad no subía y otro cliente con la ficha antigua no recibía 409. Valorar bloquea la fila de la vulnerabilidad hasta el final de la transacción (es corta). La columna nueva obliga a ejecutar `sql/reset.sql` en las BD locales, porque `schema.sql` usa `CREATE TABLE IF NOT EXISTS`. Pendiente de comprobar en el test de *lost update*: si se cambian a la vez el CVSS y otro campo, la versión puede subir 2 en lugar de 1.

## D-015 · Login con JWT y permisos por rol en el backend
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: el enunciado pide autenticación por token o sesión con tres perfiles (ADMIN, ANALYST, VIEWER), contraseñas con hash y salt, y comprobar los roles en el backend sin fiarse del cliente. La API la usan dos clientes distintos: el de Jorge (DI) y la app Android de Yoel (PMDM). El resto de la seguridad (modelo de amenazas, guardar el token en el cliente, ocultar botones según el rol) es de Jorge.
- Decisión:
  1. **JWT en vez de sesión.** Al hacer login, el backend devuelve un token firmado con quién eres y tu rol. El cliente lo manda en cada petición en la cabecera `Authorization: Bearer <token>`. El servidor no guarda ninguna sesión.
  2. **El token dura 1 hora.** Después, 401 y hay que volver a hacer login. No hay *refresh token* de momento.
  3. **Lo hacemos con el módulo de Spring** (`oauth2-resource-server`), no con una librería y un filtro escritos por nosotros. Spring valida la firma, la caducidad y el emisor de cada token.
  4. **Firma HS256 con un secreto** que vive en `application-local.properties`, el archivo que no se sube a git. Cada ordenador tiene el suyo.
  5. **Contraseñas con BCrypt**, que mete un salt aleatorio en cada hash y es lento a propósito para frenar la fuerza bruta. Hay un usuario de prueba por rol en `data.sql`; sus contraseñas son ficticias y están en el README.
  6. **Todas las reglas por rol en un único sitio**, `SecurityConfig`, copiadas de `docs/api/FUNCIONALIDADES.md`: consultar, todos; proveedores, solo ADMIN; el resto de cambios, ADMIN y ANALYST. Lo que no es `/api` se rechaza (*denegar por defecto*).
  7. **El login devuelve también el usuario, el rol y la duración**, para que los clientes no tengan que abrir el token para saber qué botones mostrar.
  8. **Sin CSRF.** Ese ataque aprovecha que el navegador manda las cookies solo; nuestro token va en una cabecera que el cliente pone a mano.
- Alternativas descartadas y por qué: sesión con cookie, porque en Android hay que gestionar las cookies a mano y obliga al servidor a guardar estado. Librería jjwt con un filtro propio, porque es más código de seguridad escrito por nosotros y un fallo ahí es un agujero. Token de 15 minutos (obliga a hacer login demasiado a menudo sin *refresh token*) o de 8 horas (un token robado vale demasiado tiempo). Reglas con `@PreAuthorize` en cada controller, porque quedarían repartidas en cinco archivos. Devolver solo el token, porque los clientes tendrían que decodificarlo para leer el rol.
- Consecuencias: un token no se puede anular antes de que caduque (como mucho vale 1 hora). Cada miembro del equipo tiene que generar su propio `jwt.secret` para arrancar el backend (README). La demo de "operación no autorizada" de la defensa es un VIEWER intentando crear algo: 403.

## D-016 · Controllers finos y errores en formato estándar
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: con los services terminados, faltaba exponerlos por HTTP y que los errores llegaran a los clientes con un código y un formato coherentes. Hasta ahora, un error salía como la página HTML de Spring (*Whitelabel*), que un cliente no sabe leer.
- Decisión:
  1. **Los controllers solo traducen HTTP a Java**: reciben la petición, validan con `@Valid`, llaman al service y devuelven su respuesta. Toda la lógica sigue en los services.
  2. **Un POST que crea devuelve 201**; el resto, 200. La excepción es `POST /api/vulnerabilities/{id}/assessment`, que devuelve 200 porque, si la valoración ya existe, la revalora en vez de crear otra.
  3. **Quién hace la petición sale del token** (`authentication.getName()`), nunca del cuerpo de la petición. Así nadie puede comentar o reabrir en nombre de otro.
  4. **Errores en formato `ProblemDetail`** (estándar RFC 9457, ya incluido en Spring), desde un manejador global: 404 si no existe lo de la URL, 400 si un dato está mal, 409 si choca con lo que ya hay (CVE repetido, versión antigua), 401 si el login falla y 500 si el fallo es nuestro.
  5. **En los errores de validación se dice qué campos fallan** (`errors: {"title": "must not be blank"}`), para que los clientes puedan marcar el campo en el formulario.
  6. **Los errores de la BD no se enseñan tal cual**: el mensaje de PostgreSQL muestra nombres de tablas y restricciones. El cliente recibe un 409 genérico y el detalle queda en el log.
  7. **El login fallido dice siempre "Credenciales incorrectas"**, sin distinguir si el usuario no existe o si la contraseña está mal, para no dar pistas de qué usuarios existen.
  8. **No hay un manejador para "cualquier excepción".** Atraparía también los 401 y 403 de Spring Security y los convertiría en 500.
  9. **Los reenvíos internos a `/error` están permitidos** en la seguridad. Sin esto, un 400 por un campo vacío en el login salía como 401: Spring reenvía la petición a `/error` para montar la respuesta, y la seguridad bloqueaba ese reenvío (explicado en `docs/DEFENSA.md`).
  10. **`GET /api/providers/{id}/report` se deja para después.** Está en la tabla 6 del enunciado, pero no cabe en la entrega 1.
- Alternativas descartadas y por qué: un formato de error inventado por nosotros, porque `ProblemDetail` es un estándar que los clientes ya conocen y no hay que crear clases. Gestionar los errores con try/catch en cada controller, porque se repetiría en todos. Confiar solo en el reenvío a `/error`, porque devuelve un formato distinto y depende de la seguridad.
- Consecuencias: Jorge y Yoel reciben todos los errores con la misma forma. Si mañana se añade una excepción nueva, solo hay que añadir un método al manejador global.

## D-017 · CORS: el cliente web de Jorge (React) en el puerto 5173
- Fecha: 06/12/2026
- Responsable: Guille
- Contexto: el navegador bloquea las peticiones de una web a un servidor de otro origen, y un puerto distinto ya cuenta como otro origen. El cliente de Jorge corre en un puerto y el backend en el 8080, así que sin CORS sus peticiones no llegarían. A la app Android de Yoel no le afecta: CORS es una protección del navegador.
- Decisión:
  1. El backend acepta peticiones del navegador solo desde los orígenes de `cors.allowed-origins`, en `application.properties`.
  2. De momento, `http://localhost:5173`, el puerto por defecto de Vite, la herramienta habitual para crear proyectos React. Lo hemos fijado nosotros para que Jorge pueda empezar ya; se cambia sin tocar código.
  3. Solo se permiten los métodos (GET, POST, PUT, PATCH) y las cabeceras (`Authorization`, `Content-Type`) que la API usa de verdad.
- Alternativas descartadas y por qué: aceptar cualquier origen (`*`), porque cualquier web podría usar la API desde el navegador de un usuario con sesión iniciada. Escribir el origen dentro del código, porque cambiar de puerto obligaría a recompilar.
- Consecuencias: si Jorge usa otro puerto, o cuando se despliegue el cliente con su dominio, basta con añadir ese origen a la propiedad.

## D-018 · App Android nativa con Kotlin y Jetpack Compose
- Fecha: 08/12/2026
- Responsable: Yoel
- Contexto: el ROADMAP dejaba abierta la pregunta de si la app móvil tenía que ser nativa o valía Ionic. El módulo de PMDM evalúa desarrollo Android, y la app solo necesita login, listado y detalle contra la API.
- Decisión: app nativa en `android-app/`, escrita en Kotlin y con la interfaz en Jetpack Compose (Material 3). Un solo módulo `app`, `minSdk` 26 y `targetSdk` 36.
- Alternativas descartadas y por qué: Ionic reutilizando el cliente de Jorge, porque no sería desarrollo Android y PMDM quedaría sin cubrir. Vistas XML clásicas, porque piden el doble de ficheros (layout + código) y Compose es lo que recomienda Google ahora.
- Consecuencias: se abre con Android Studio o IntelliJ. Gradle necesita un JDK 17 o 21 (con el 25 de Spring no arranca).

## D-019 · Capas de la app: pantalla → ViewModel → repositorio → Retrofit
- Fecha: 08/12/2026
- Responsable: Yoel
- Contexto: las tres pantallas llaman a la API, y cada una tiene que enseñar carga, datos o error.
- Decisión:
  1. Retrofit + Gson para las llamadas. Las clases de `ApiModels.kt` copian la forma de los DTO del backend.
  2. Un `VulnerabilityRepository` es el único que habla con la API y convierte los errores HTTP en mensajes para el usuario (401, 403, 404, sin conexión).
  3. Un ViewModel por pantalla, con su estado en `UiState` (Loading, Success o Error).
  4. Las dependencias se crean una sola vez en `VulnFollowUpApp` y se pasan a mano, sin librería de inyección.
- Alternativas descartadas y por qué: llamar a la API desde la pantalla, porque mezcla interfaz y red, y la llamada se repetiría al girar el móvil. Ktor como cliente HTTP, porque Retrofit es el que se ve en clase y tiene más ejemplos. Hilt para la inyección, porque con tres pantallas añade configuración sin aportar nada.
- Consecuencias: para añadir una pantalla nueva (en febrero, filtros y cambio de estado) basta con un método más en el repositorio y su ViewModel.

## D-020 · El token JWT se guarda en SharedPreferences con su caducidad
- Fecha: 08/12/2026
- Responsable: Yoel
- Contexto: el backend devuelve un token que dura 1 hora (D-015). Sin guardarlo, habría que hacer login cada vez que se abre la app.
- Decisión: se guardan el token, el usuario, el rol y la hora de caducidad en `SharedPreferences`. Un interceptor de OkHttp añade `Authorization: Bearer` a todas las peticiones menos al login. Si el token ha caducado al abrir la app, o la API responde 401, se borra la sesión y se vuelve al login.
- Alternativas descartadas y por qué: guardarlo solo en memoria, porque se perdería al cerrar la app. `EncryptedSharedPreferences` o DataStore, porque de momento no aportan mucho con la API en HTTP en local; se revisará en febrero junto con HTTPS.
- Consecuencias: el rol se muestra en la cabecera, pero quien decide los permisos sigue siendo el backend (D-015).

## D-021 · HTTP sin cifrar permitido solo hacia el PC de desarrollo
- Fecha: 08/12/2026
- Responsable: Yoel
- Contexto: desde Android 9 las apps no pueden usar HTTP sin cifrar, y el backend en local va por `http://`. Desde el emulador, el PC es `10.0.2.2`.
- Decisión: `res/xml/network_security_config.xml` permite HTTP solo para `10.0.2.2` y `localhost`. La URL de la API está en `ApiClient.BASE_URL`.
- Alternativas descartadas y por qué: `usesCleartextTraffic="true"` en el manifiesto, porque permitiría HTTP hacia cualquier servidor. Poner la URL en `BuildConfig`, porque el JDK que trae IntelliJ no compila el `BuildConfig.java` generado, y una constante en Kotlin hace lo mismo.
- Consecuencias: en un móvil físico hay que cambiar `BASE_URL` por la IP del PC y añadirla al fichero de red. Con HTTPS (febrero) el fichero dejará de hacer falta.

## D-022 · Cliente web con Ionic React y TypeScript estricto
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: DI pide un cliente SPA con un framework de componentes (React, Angular, Vue o Ionic), arquitectura por componentes y tipado estricto.
- Decisión: Ionic React 9 + React 19 + TypeScript (`strict`) + Vite, con la misma estructura que la práctica LogiTrack React.
- Alternativas descartadas y por qué: Ionic Angular, porque en clase el bloque de React es el más reciente y así el intermodular cubre las actividades 11-13; React sin Ionic, porque Ionic aporta componentes accesibles (formularios, listas, buscador) y deja la app lista para empaquetar con Capacitor.
- Consecuencias: el puerto de desarrollo es el 5173 de Vite (el que permite el CORS del backend, D-017).

## D-023 · Peticiones con fetch envuelto en un único servicio (api.ts)
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: todas las pantallas necesitan enviar el token, conocer la URL de la API y tratar los errores igual.
- Decisión: una sola función `apiFetch` que añade `Authorization: Bearer`, lee la URL de `VITE_API_URL`, convierte los errores ProblemDetail en `ApiError` y cierra la sesión ante un 401. Las peticiones se cancelan con `AbortController` al salir de la pantalla.
- Alternativas descartadas y por qué: Observables (RxJS), porque una petición HTTP devuelve una sola respuesta y una Promise basta; axios, porque añade una dependencia para lo mismo que hace `fetch`; TanStack Query, porque su caché no hace falta para la entrega 1 (posible mejora para febrero).
- Consecuencias: cambiar la URL, el formato de errores o el HTTPS (febrero) se hace en un solo fichero.

## D-024 · El token JWT se guarda en sessionStorage
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: el cliente tiene que conservar el token entre recargas para no pedir el login en cada pantalla.
- Decisión: `sessionStorage`, junto con el usuario, el rol y la caducidad leída del campo `exp`. Al caducar, la sesión se borra.
- Alternativas descartadas y por qué: `localStorage`, porque el token seguiría ahí al cerrar el navegador; cookie `httpOnly`, que es la opción más segura frente a XSS, pero obliga a cambiar el backend (emitir la cookie y protegerla con CSRF), así que queda para febrero.
- Consecuencias: cerrar la pestaña cierra la sesión. El cliente nunca comprueba la firma del token: eso lo hace el backend.

## D-025 · Guard de rutas en el cliente, con returnUrl solo interno
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: hay pantallas que solo pueden usar ADMIN y ANALYST (crear y cambiar estados).
- Decisión: `ProtectedRoute` comprueba la sesión y el rol. Sin sesión redirige al login con `returnUrl`; sin rol, a `/unauthorized`. El login solo acepta `returnUrl` que empiecen por una sola `/`. Las páginas se cargan con `lazy()` dentro del guard.
- Alternativas descartadas y por qué: ocultar solo los botones, porque se podría entrar escribiendo la URL; aceptar cualquier `returnUrl`, porque permitiría redirigir a una web externa (open redirect).
- Consecuencias: el guard es comodidad para el usuario; la seguridad real sigue siendo el backend (401/403, D-015).

## D-026 · Diseño con Tailwind CSS y tema oscuro de ciberseguridad
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: la interfaz por defecto de Ionic no transmitía el propósito de la herramienta.
- Decisión: Tailwind CSS 3 (como en la actividad 13), con el reset de Tailwind desactivado para no chocar con el de Ionic. Los componentes de Ionic se tematizan con sus variables CSS, porque Tailwind no entra en su Shadow DOM.
- Alternativas descartadas y por qué: solo CSS propio, porque Tailwind permite maquetar sin salir del componente y es lo trabajado en clase; Tailwind 4, porque la práctica de clase usa la versión 3.
- Consecuencias: las animaciones se desactivan si el sistema pide reducir el movimiento (WCAG 2.3.3).

## D-027 · CI con GitHub Actions y despliegue en Vercel
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: queremos detectar fallos antes de fusionar un PR y tener el front publicado sin pasos manuales.
- Decisión: un workflow (`frontend.yml`) que, en cada PR y push, ejecuta `npm ci`, lint, tests, `npm audit` y build; y despliega en Vercel desde `develop` (preview) y `main` (producción) si existen los secretos. El token del workflow solo tiene permiso de lectura y se cancelan las ejecuciones antiguas de la misma rama.
- Alternativas descartadas y por qué: la integración directa de Vercel con GitHub, porque el repositorio es de una cuenta personal y obliga a instalar la app de Vercel en ella; GitHub Pages, porque no admite reescrituras de rutas para una SPA ni cabeceras de seguridad.
- Consecuencias: el despliegue se activa cuando el dueño del repositorio añade `VERCEL_TOKEN`, `VERCEL_ORG_ID` y `VERCEL_PROJECT_ID`. Mientras el backend no esté desplegado, la versión publicada solo muestra la interfaz.

## D-028 · PostgreSQL con Docker Compose para desarrollo local
- Fecha: 08/12/2026
- Responsable: Jorge
- Contexto: para probar el front hacía falta una base de datos, y no todos tenemos PostgreSQL instalado (D-005).
- Decisión: `docker-compose.yml` con PostgreSQL 16, usuario y base de datos `vulnfollowup`, volumen persistente y healthcheck. La contraseña se lee de `.env` (ignorado por git; plantilla en `.env.example`).
- Alternativas descartadas y por qué: escribir la contraseña en el `docker-compose.yml`, porque acabaría en el repositorio.
- Consecuencias: PostgreSQL local sigue siendo válido (opción B del README). Queda en #6 dockerizar el backend y sacar los secretos a ficheros.

## D-029 · HTTPS con un perfil `ssl` y certificado autofirmado generado con keytool
- Fecha: 11/12/2026
- Responsable: Jorge (con Guille)
- Contexto: el hito pide la API sobre HTTPS con un certificado en local. Los clientes en desarrollo (web en `localhost:5173` y Android en el emulador con `10.0.2.2:8080`) usan HTTP y no confían en un certificado autofirmado.
- Decisión: perfil `ssl` (`application-ssl.properties`) con HTTPS en el puerto 8443 y un almacén PKCS12 generado con `keytool`. La contraseña va en `application-local.properties` (ignorado) y el `.p12` no se sube (`*.p12` en `.gitignore`). Sin el perfil, la API sigue en HTTP 8080 para los clientes. El CI genera un certificado temporal y pasa la colección de Postman contra HTTPS.
- Alternativas descartadas y por qué: HTTPS siempre activo, porque rompía el emulador de Android y el desarrollo del front hasta que confíen en el certificado. Subir el `.p12` al repositorio, porque contiene la clave privada.
- Consecuencias: para la entrega 2 hay que hacer que los clientes confíen en el certificado (o usar uno de una autoridad al desplegar) y activar HTTPS por defecto.

## D-030 · Importación JSON en segundo plano, en una sola transacción
- Fecha: 11/12/2026
- Responsable: Jorge
- Contexto: el hito pide importar un fichero con 20 o más vulnerabilidades, validarlo, hacer rollback completo si algo falla, devolver un informe y ejecutar la tarea pesada en segundo plano.
- Decisión: `POST /api/imports/vulnerabilities` responde `202` con un `jobId` y manda el trabajo a un `ExecutorService` de 2 hilos fijos. El hilo trabajador abre una única transacción (`ImportTransactionService`): valida todos los elementos, guarda reutilizando el alta normal y, ante cualquier error, lanza una `RuntimeException` para el rollback. El estado de los trabajos vive en un `ConcurrentHashMap` con objetos inmutables (recurso compartido entre los hilos de Tomcat y los del pool). El resultado se registra en `audit_logs` con un DAO JDBC, fuera de la transacción, para que quede constancia aunque haya rollback. Los activos van por nombre en el fichero.
- Alternativas descartadas y por qué: importar en la propia petición (bloquea el hilo de Tomcat con ficheros grandes); guardar las correctas y saltar las erróneas (el enunciado pide todo o nada); `newCachedThreadPool` (sin límite de hilos: riesgo de denegación de servicio); `HashMap` con `synchronized` en todos los métodos (funciona, pero bloquea las consultas de estado mientras se actualiza otro trabajo).
- Consecuencias: el estado de los trabajos se pierde al reiniciar el servidor (está en memoria). Para la entrega 2 se puede guardar en una tabla.

## D-031 · <título>
- Fecha:
- Responsable:
- Contexto:
- Decisión:
- Alternativas descartadas y por qué:
- Consecuencias:
