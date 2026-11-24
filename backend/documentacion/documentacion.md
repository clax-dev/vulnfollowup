# Documentación del progreso: backend de VulnFollowUp

- **Responsable:** Guillermo (backend: Acceso a Datos + Programación de Servicios y Procesos)
- **Fuentes:** historial de git, PR e issues del repositorio, y las sesiones de diseño

## Resumen

El modelo de datos está pasado a SQL y el backend conecta con PostgreSQL en local, creando las tablas al arrancar. Todavía no hay código Java propio. El diagrama sigue siendo un borrador, por detrás del SQL.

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

## Estado de las tareas de backend

| Issue | Estado |
|---|---|
| #6 PostgreSQL y conexión | En curso; conexión local y README hechos, falta Docker |
| #8 Diagrama entidad-relación | En curso; borrador sin validar |
| #7 Contrato de la API | Sin empezar |

## Uso de IA (para `docs/USO_IA.md`)

| Fecha | Persona | Herramienta | Para qué | Qué se revisó o corrigió |
|---|---|---|---|---|
| 24/11/2026 | Guillermo | Claude | Analizar el enunciado, revisar el modelo de datos y completar columnas y conexiones del borrador E-R, dibujar la imagen del diagrama y redactar esta documentación, y corregir el porqué de las relaciones, escrito primero por Guillermo. También: proponer el SQL, separarlo en tres archivos, guiar la configuración y diagnosticar los errores de conexión | _(completar por Guillermo al rehacer el diagrama)_ |

## Próximos pasos

1. Empezar el backend: entidad `Asset` hasta `GET /api/assets`.
2. Preparar el contrato de la API con Jorge y Yoel (#7).
3. Actualizar el diagrama (#8) y resolver `../problema.md`.
4. Añadir `docker-compose.yml` para cerrar la #6.
5. Confirmar con el profesor qué cuenta como 60 % en la entrega del 11/12.
6. Registrar las horas en `docs/ipe/horas/guille.csv`, que solo tiene la cabecera.
