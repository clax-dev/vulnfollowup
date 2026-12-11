# Documentación del progreso: backend de VulnFollowUp

- **Responsable:** Guillermo (backend: Acceso a Datos + Programación de Servicios y Procesos)
- **Fuentes:** historial de git, PR e issues del repositorio, y las sesiones de diseño

## Resumen

El modelo de datos está pasado a SQL y el backend conecta con PostgreSQL en local, creando las tablas al arrancar. Ya hay código Java propio: la estructura de capas y las entidades JPA de las 9 tablas, comprobadas al arrancar con `ddl-auto=validate`. El diagrama sigue siendo un borrador, por detrás del SQL.

## Avance 1: creación del proyecto

| Qué | Referencia |
|---|---|
| Commit inicial con la estructura del repo y el proyecto Spring Boot en `backend/` | `5c9ad0d` (Guillermo) |
| Decisión D-001: Spring Boot 4, Java 25, Maven, Spring Data JPA y PostgreSQL | `docs/DECISIONES.md` |
| Incorporadas las normas del equipo, plantillas y roadmap | PR #1 y #2 |
| Asignadas a backend las tareas #6 (PostgreSQL) y #8 (diagrama E-R), y la #7 (contrato de la API) entre los tres | Issues |

El proyecto incluye las dependencias de Data JPA, Security, Validation, Web MVC y el driver de PostgreSQL.

### Normas del equipo que cambian la forma de trabajar

- Registro de horas por persona (PR #14, Jorge).
- Cada PR necesita dos aprobaciones (PR #12, Jorge).

## Avance 2: revisión del entorno

| Hallazgo | Consecuencia |
|---|---|
| PostgreSQL 18 está en marcha y ocupa el puerto 5432 | Se puede empezar con la base local |
| No se ha encontrado Docker, y WSL no está instalado | El criterio de `docker compose` de la #6 sigue pendiente |
| `JAVA_HOME` apunta a JDK 21, y JDK 25 está instalado aparte | Hay que cambiarlo antes de compilar |
| `feature/db-setup` está 2 commits por detrás de `develop` y no tiene trabajo propio | Hay que actualizarla antes de empezar |

Se decidió usar primero PostgreSQL local y añadir Docker después.

## Avance 3: diseño de la base de datos

Entidades del enunciado (pág. 6): roles, usuarios, activos, proveedores, vulnerabilidades, valoraciones CVSS, comentarios y auditoría. Se añade una tabla intermedia entre vulnerabilidades y activos (N:M, pág. 10).

### Qué hace cada tabla

| Tabla | Para qué sirve | Ejemplo de fila | Origen |
|---|---|---|---|
| `roles` | Los perfiles que deciden qué puede hacer cada usuario | ANALYST | Pág. 4 |
| `users` | Las cuentas con las que se entra en la aplicación. La contraseña se guarda como hash | Ana, con rol ANALYST | Págs. 4 y 9 |
| `assets` | El inventario de lo que hay que proteger. Los activos se desactivan, no se borran | API de pagos, en producción, ACTIVO | Págs. 4, 5 y 6 |
| `providers` | Las empresas TIC externas que prestan activos, para controlar el riesgo que suponen | HostingSur S.L., criticidad alta | Págs. 13 y 14 |
| `vulnerabilities` | Los fallos de seguridad y cómo va su arreglo. Es la tabla central | VFU-0012, pendiente de remediación | Págs. 4, 5 y 6 |
| `vulnerability_asset` | Une cada fallo con los activos a los que afecta, porque es una relación N:M | VFU-0012 afecta a la API de pagos | Págs. 4 y 10 |
| `cvss_assessments` | Lo grave que es técnicamente un fallo y cómo se justifica. No dice si está arreglado | 9,8, crítica, con su vector | Págs. 3, 4 y 6 |
| `comments` | Lo que se anota mientras se arregla un fallo: comentarios y evidencias | "Parche aplicado", escrito por Ana | Págs. 5 y 6 |
| `audit_logs` | El historial de cambios. Se añaden filas, pero no se editan ni se borran | Ana cambió VFU-0012 de ABIERTA a PENDIENTE | Págs. 6 y 10 la nombran; el detalle es decisión propia |

### Relaciones

| Relación | Tipo | Porqué |
|---|---|---|
| `users` → `roles` | N:1 | Cada usuario ha de tener un rol (se conecta con el ID). Un mismo rol lo pueden tener muchos usuarios |
| `assets` → `users` (responsable) | N:1 | Cada activo tiene un responsable asignado. Un responsable puede tener muchos activos |
| `comments` → `users` | N:1 | Los usuarios documentan en comentarios el trabajo que van realizando (progreso, corrección, etc.). Cada comentario lo escribe un solo usuario y un usuario puede escribir muchos |
| `audit_logs` → `users` | N:1 | Cada registro guarda qué usuario hizo el cambio, para que quede constancia. Un usuario puede tener muchos cambios registrados |
| `assets` → `providers` | N:1 | Un proveedor puede prestar muchos activos. Cada activo lo presta como mucho un proveedor, o ninguno si es propio |
| `comments` → `vulnerabilities` | N:1 | Sirve de seguimiento del progreso. Una vulnerabilidad puede tener muchos comentarios, para que el registro sea lo más elaborado posible, y cada comentario trata de una sola vulnerabilidad |
| `vulnerabilities` ↔ `assets` | N:M | Un activo puede tener muchas vulnerabilidades a la vez y una misma vulnerabilidad puede afectar a varios activos |
| `cvss_assessments` - `vulnerabilities` | 1:1 | Indica la gravedad técnica de la vulnerabilidad (versión, vector, puntuación y severidad). Cada vulnerabilidad tiene como mucho una valoración y cada valoración es de una sola vulnerabilidad |
| `vulnerabilities` → `users` (responsable) | N:1 | Cada vulnerabilidad tiene como mucho un usuario asignado para revisarla y arreglarla. Un usuario puede tener muchas vulnerabilidades asignadas |

### Esquema de las tablas

![Diagrama de tablas y relaciones](diagrama-er.png)

Borrador anterior al SQL: las columnas en rojo ya no están en `schema.sql`, que es la versión vigente. El código para dbdiagram está en [diagrama-er.dbml](diagrama-er.dbml).

### Decisiones tomadas

1. **Una valoración CVSS por vulnerabilidad (1:1).** Alternativa descartada: 1:N con historial. Motivo: el control de versiones de valoraciones es una ampliación (apartado 15, pág. 23).
2. **La clave del proveedor va en `assets`**, porque es el lado de "muchos".
3. **El ADMIN puede leer los comentarios, pero no editarlos**, porque escribiría en nombre de otra persona. Es una regla de permisos del backend.

La 1 y lo decidido sobre proveedor y responsable están en `docs/DECISIONES.md` (D-002 y D-003).

### Errores detectados y corregidos

- Poner en `assets` los estados de una vulnerabilidad. Ahora es ACTIVO / INACTIVO.
- Conectar columnas por tener valores parecidos. Una clave foránea apunta a la fila a la que pertenece.
- Conectar los usuarios con el nombre del rol, en vez de con su `id`.

### Pendiente en el modelo

Hecho en `schema.sql`:

- [x] Quitar las columnas que sobraban
- [x] Poner los 4 estados de vulnerabilidad y los 5 niveles de severidad
- [x] Renombrar `riesgo` a `criticidad` y separar el contrato de la fecha de revisión
- [x] Poner columnas obligatorias y únicas
- [x] Añadir la columna para `@Version`

Por hacer:

- [ ] Actualizar el diagrama para que coincida con `schema.sql`
- [ ] Unificar el idioma de los nombres (el contrato acuerda JSON en inglés y camelCase)
- [ ] Rehacer el diagrama desde cero con `../problema.md`

## Avance 4: conexión con PostgreSQL

Por dónde pasa el dato: Spring lee la configuración, HikariCP abre las conexiones y el driver JDBC habla con PostgreSQL en el puerto 5432.

### Usuario y base de datos

Se crean una sola vez en cada PC, porque el backend necesita que existan para conectarse:

- Usuario `vulnfollowup`, sin permisos de administrador (mínimo privilegio).
- Base de datos `vulnfollowup`, de la que es dueño ese usuario.

### Configuración

| Archivo | Para qué sirve | ¿Se sube? |
|---|---|---|
| `application.properties` | Dirección de la base, usuario y scripts de arranque | Sí |
| `application-local.properties` | La contraseña de cada uno | No, está en `.gitignore` |
| `application-local.properties.example` | Plantilla vacía para el equipo | Sí |

`ddl-auto=validate`: Hibernate comprueba que las tablas coinciden con las entidades, pero no las crea.

### Scripts SQL (`backend/sql`)

| Archivo | Qué hace | Cuándo se ejecuta |
|---|---|---|
| `schema.sql` | Crea las tablas que falten (`CREATE TABLE IF NOT EXISTS`) | En cada arranque |
| `data.sql` | Inserta los roles si no están (`ON CONFLICT DO NOTHING`) | En cada arranque, después |
| `reset.sql` | Borra todas las tablas | Solo a mano |

Los `DROP` están aparte porque, si los ejecutara Spring, se perderían los datos en cada arranque. Los otros dos son idempotentes: se pueden repetir sin cambiar el resultado.

Reglas de borrado:

| Regla | Dónde | Motivo |
|---|---|---|
| `CASCADE` | Valoración, comentarios y tabla intermedia, al borrar una vulnerabilidad | No tienen sentido sin ella |
| `SET NULL` | Proveedor del activo y responsable de la vulnerabilidad | Quedan sin asignar |
| `RESTRICT` | Usuarios, roles y activos en uso | Evita perder historial |

Limitaciones: `IF NOT EXISTS` no modifica una tabla que ya existe, y la ruta `file:sql/` obliga a arrancar desde `backend`.

### Errores detectados y corregidos

- Contraseña distinta en PostgreSQL y en `application-local.properties`.
- Ruta `classpath:` cuando los scripts están fuera de `resources`. Se cambió a `file:`.
- Ejecutar `mvnw` desde la raíz en vez de desde `backend`.

### Comprobación

`mvnw test` pasa con la base conectada, también con las tablas ya creadas.

## Avance 5: capas del backend y primeras entidades

### Capas

Cada capa solo usa la de debajo. El dato de una petición baja y la respuesta sube:

| Capa (paquete) | Qué hace | Ejemplo |
|---|---|---|
| `security` | Comprueba quién eres y qué rol tienes antes de entrar | Un VIEWER no puede cambiar estados |
| `controller` | Recibe la petición HTTP y devuelve la respuesta con su código | `PATCH /api/vulnerabilities/12/status` → 200 o 409 |
| `dto` | Lo que entra y sale por la API, separado de las tablas | `VulnerabilityResponse` sin datos internos |
| `service` | Las reglas del negocio y las transacciones | No se puede pasar de OPEN a CLOSED |
| `repository` | Lee y guarda entidades en la base | `findByStatus(OPEN)` |
| `entity` | Una clase por tabla: una instancia es una fila | `Vulnerability` ↔ `vulnerabilities` |

Las transiciones de estado se validan en el Service: si no están permitidas lanza una excepción y un `@RestControllerAdvice` la convierte en **409 Conflict**. La base de datos protege que los datos sean válidos; el Service protege que los cambios sean válidos.

### Entidades creadas (`entity/`)

| Clase | Tabla | Relaciones |
|---|---|---|
| `Role` + enum `RoleName` | `roles` | — |
| `AppUser` | `users` | N:1 con `Role` (`tipo_rol`, obligatorio) |
| `Vulnerability` + enum `VulnerabilityStatus` | `vulnerabilities` | N:1 con `AppUser` (`responsable`, opcional) |
| `Provider` + enum `Criticality` | `providers` | — |
| `Asset` + enum `AssetStatus` | `assets` | N:1 con `AppUser` (`responsable`, obligatorio) y N:1 con `Provider` (`proveedor`, opcional) |
| (sin clase propia) | `vulnerability_asset` | N:M entre `Vulnerability` y `Asset`, mapeada desde `Vulnerability` con `@ManyToMany` |
| `CvssAssessment` + enum `Severity` | `cvss_assessments` | 1:1 con `Vulnerability` (`vulnerabilidad`, obligatoria y única) |
| `Comment` + enum `CommentType` | `comments` | N:1 con `Vulnerability` y N:1 con `AppUser` (autor) |
| `AuditLog` | `audit_logs` | N:1 con `AppUser` (quién hizo el cambio) |

Se empezó por las tablas de las que dependen las demás: no se puede mapear el responsable de una vulnerabilidad sin tener antes el usuario, ni el usuario sin el rol.

### Decisiones tomadas

| Decisión | Motivo | Alternativa descartada |
|---|---|---|
| Columnas en español en la base y atributos en inglés en Java, unidos con `@Column(name = ...)` | No hay que rehacer `schema.sql` ni el diagrama | Renombrar las columnas a inglés |
| Clase en singular y tabla en plural (`Vulnerability` → `vulnerabilities`) | Una entidad representa una fila | Clase en plural |
| Enums guardados como texto (`EnumType.STRING`) | Se guarda `OPEN`, que es lo que exige el CHECK | `ORDINAL`: guarda 0, 1, 2 y rompe el CHECK |
| `columnDefinition = "TEXT"` en descripción y referencias | Sin él, `validate` espera `varchar(255)` y falla | `@Lob`: en PostgreSQL usa otro tipo de almacenamiento |
| `Instant` para `TIMESTAMPTZ` y `LocalDate` para `DATE` | Son los tipos Java equivalentes | `LocalDateTime`: pierde la zona horaria |
| La fecha de alta de una vulnerabilidad la pone el backend (`@PrePersist`) | Hibernate envía NULL y el `DEFAULT now()` no llega a actuar | `@CreationTimestamp`: solo existe en Hibernate |
| `@Version` sin setter en `Vulnerability` | Hibernate la sube en cada cambio y detecta el *lost update* | Manejarla a mano |
| Constructor vacío `protected` y otro público con los campos obligatorios | JPA necesita el vacío; el público impide crear objetos incompletos | Constructor vacío público |
| Relaciones `@ManyToOne` con carga `LAZY` | El dato relacionado solo se lee si se usa | `EAGER`, el valor por defecto: consultas de más |
| Relaciones en un solo sentido (el usuario no tiene la lista de sus vulnerabilidades) | Esa lista se saca con una consulta en el Repository | Relación en los dos sentidos: solo si algún caso de uso la necesita |
| Entidad `AppUser` en lugar de `User` | Spring Security ya tiene una clase `User` | Usar `User` y escribir nombres completos en la capa de seguridad |
| `owner` en `Asset` y `assignee` en `Vulnerability`, aunque las dos columnas se llamen `responsable` | Son papeles distintos: dueño del activo y persona que arregla el fallo | Llamar igual a los dos |
| `tipo_asset` y `entorno` como texto libre | `schema.sql` no limita sus valores | Enum con su CHECK (pendiente de decidir) |
| `Role` sin constructor público ni setters | Los roles los carga `data.sql`; la aplicación solo los lee | — |
| La contraseña se llama `passwordHash` y el hash lo calcula el Service con BCrypt | El nombre deja claro que nunca hay texto plano | — |
| `vulnerability_asset` sin entidad propia, con `@ManyToMany` + `@JoinTable` | La tabla solo guarda las dos claves foráneas | Entidad `VulnerabilityAsset` con clave compuesta: solo hace falta si la relación tiene datos propios (por ejemplo, un estado distinto en cada activo) |
| `getAssets()` de solo lectura; para cambiar la lista, `addAsset` / `removeAsset` | Nadie puede vaciar o sustituir el `Set` desde fuera. Si algún día hay reglas al asociar un activo, van en esos dos métodos | Devolver el `Set` tal cual |
| `Set` en lugar de `List` para los activos | Hibernate inserta o borra solo la fila que cambia | `List`: borra todas las filas de esa vulnerabilidad y las vuelve a insertar |

### Cómo funciona la relación N:M entre vulnerabilidades y activos

**Dónde está en el código:** `entity/Vulnerability.java`, líneas 72-77 (el campo es la línea 77). Los métodos para usarlo están en las líneas 167-177.

```java
@ManyToMany(fetch = FetchType.LAZY)
@JoinTable(
        name = "vulnerability_asset",                    // tabla intermedia
        joinColumns = @JoinColumn(name = "vulnerabilidad"),  // columna que apunta a esta vulnerabilidad
        inverseJoinColumns = @JoinColumn(name = "activo"))   // columna que apunta al activo
private Set<Asset> assets = new HashSet<>();
```

**La idea clave:** en Java los activos están *dentro* de la vulnerabilidad (un `Set<Asset>`), pero en la base la tabla `vulnerabilities` **no tiene ninguna columna `assets`**. Las parejas se guardan aparte, en `vulnerability_asset`. `@JoinTable` le dice a Hibernate cómo pasar de una forma a la otra, en los dos sentidos.

| Sentido | Qué escribe el programador | Qué SQL lanza Hibernate |
|---|---|---|
| Leer | `vulnerability.getAssets()` | `SELECT a.* FROM assets a JOIN vulnerability_asset va ON va.activo = a.id WHERE va.vulnerabilidad = ?`. Es `LAZY`: se ejecuta al llamar al método, no al cargar la vulnerabilidad |
| Añadir | `vulnerability.addAsset(asset)` | `INSERT INTO vulnerability_asset (vulnerabilidad, activo) VALUES (?, ?)` al hacer commit |
| Quitar | `vulnerability.removeAsset(asset)` | `DELETE FROM vulnerability_asset WHERE vulnerabilidad = ? AND activo = ?` al hacer commit |

**Por qué no hace falta escribir el `INSERT`:** dentro de una transacción (`@Transactional` en el Service), Hibernate apunta las entidades que carga y guarda una foto de cómo estaban. Al hacer commit compara la foto con el estado actual (*dirty checking*) y lanza solo el SQL de las diferencias. El programador describe el estado que quiere y Hibernate calcula las operaciones.

```
Service (@Transactional)
  │ vulnerabilityRepository.findById(7) ──► SELECT ──► entidad vigilada + foto del Set {1, 2}
  │ vulnerability.addAsset(asset3)          (solo cambia el objeto en memoria: {1, 2, 3})
  ▼ commit ──► compara {1, 2} con {1, 2, 3} ──► INSERT INTO vulnerability_asset (7, 3)
```

**⚠ Cuándo no funciona:**

- **Fuera de una transacción**, o con un objeto que Hibernate no está vigilando (por ejemplo, uno construido a partir de un DTO en vez de cargado con el Repository): no se guarda nada.
- **`getAssets()` fuera de la transacción:** al ser `LAZY`, la conexión ya está cerrada y salta `LazyInitializationException`. Por eso la conversión de entidad a DTO se hace en el Service, no en el Controller.
- **`getAssets().add(...)`:** lanza `UnsupportedOperationException`, porque el `Set` que devuelve es de solo lectura. Hay que usar `addAsset`.

Para ver el SQL que genera Hibernate: `spring.jpa.show-sql=true` en `application-local.properties`.

### Comprobación (01/12/2026)

Se arrancó el backend con `mvnw spring-boot:run` desde `backend`, con las 9 entidades y `ddl-auto=validate`:

| Línea del log | Qué demuestra |
|---|---|
| `HikariPool-1 - Start completed` | Conecta con PostgreSQL 18.3 en el puerto 5432 |
| `Initialized JPA EntityManagerFactory` | Hibernate comparó cada entidad con su tabla y no encontró diferencias. Si faltara una columna o no coincidiera un tipo, el arranque se pararía aquí |
| `Found 0 JPA repository interfaces` | Todavía no hay repositories (es el siguiente paso) |
| `Tomcat started on port 8080` y `Started VulnfollowupApplication in 5.068 seconds` | La aplicación queda levantada |

Avisos que quedan pendientes:

- `spring.jpa.open-in-view is enabled by default`: deja la conexión abierta hasta que termina la respuesta HTTP. Así se esconde la `LazyInitializationException` del Controller y se gastan conexiones. Hay que decidir si se desactiva.
- `Using generated security password`: Spring Security crea un usuario de prueba porque aún no hay configuración de seguridad. Desaparece al configurar el login, pero mientras tanto escribe una contraseña en el log.

### Errores detectados y corregidos

- La clase se llamaba `vulnerabilities`, en plural y minúscula. Se renombró a `Vulnerability`, y el archivo se cambió con ella.
- La entidad de usuario se llamaba `User` y chocaba con Spring Security. Se renombró a `AppUser`.

### Pendiente

- [x] Compilar y arrancar con `ddl-auto=validate` para comprobar que cada entidad coincide con su tabla.
- [x] Relación N:M entre `Vulnerability` y `Asset` (`vulnerability_asset`).
- [x] Entidades `CvssAssessment`, `Comment` y `AuditLog`.
- [ ] Decidir si `entorno` y `tipo_asset` pasan a valores cerrados.

## Estado de las tareas de backend

| Issue | Estado |
|---|---|
| #6 PostgreSQL y conexión | En curso; conexión local y README hechos, falta Docker |
| #8 Diagrama entidad-relación | En curso; borrador sin validar |
| #7 Contrato de la API | Sin empezar |

## Uso de IA (para `docs/USO_IA.md`)

| Fecha | Persona | Herramienta | Para qué                                                                                                                                                                                                                                                                                                                                                       | Qué se revisó o corrigió                                                                                                                                                                                                                         |
|---|---|---|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 24/11/2026 | Guillermo | Claude | Analizar el enunciado, revisar el modelo de datos y completar columnas y conexiones del borrador E-R, dibujar la imagen del diagrama y redactar esta documentación, y corregir el porqué de las relaciones, escrito primero por Guillermo. También: proponer el SQL, separarlo en tres archivos, guiar la configuración y diagnosticar los errores de conexión | _(completar por Guillermo al rehacer el diagrama)_                                                                                                                                                                                               |
| 30/11/2026 | Guillermo | Claude | Explicar las capas del backend, proponer y escribir las entidades JPA (`Role`, `AppUser`, `Vulnerability`, `Provider`, `Asset` y sus enums) y redactar el avance 5                                                                                                                                                                                             | Guillermo revisó cada entidad antes de pasar a la siguiente, decidió validar las transiciones en el Service y renombrar `User` a `AppUser`, y añadió comentarios a los campos de cada entidad.                                                   |
| 01/12/2026 | Guillermo | Claude | Repasar qué consultas necesita cada Repository; explicar para que casos utilizar DTO request y response, mapper y Jackson (hecho automaticamente por hibernate); actualizar la documentación siguiendo los matices de Guillermo; arrancar el backend para validar las entidades y documentar la comprobación                                                   | Guillermo decidió la estrcutura de para cada DTO diferente un paquete y decidió no crear entidad para `vulnerability_asset` si no que hacer un apartado para Asset en Vulnerability e introducir ahí la tabla intermedia. _(seguir completando)_ |

## Próximos pasos

1. Entidades terminadas y validadas contra `schema.sql` (01/12). Siguiente: los DTOs, con `Provider` como piloto, y después los repositories hasta `GET /api/assets`.
2. Preparar el contrato de la API con Jorge y Yoel (#7).
3. Actualizar el diagrama (#8) y resolver `../problema.md`.
4. Añadir `docker-compose.yml` para cerrar la #6.
5. Confirmar con el profesor qué cuenta como 60 % en la entrega del 11/12.
6. Registrar las horas en `docs/ipe/horas/guille.csv`, que solo tiene la cabecera.
