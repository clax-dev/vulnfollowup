# Documentación del progreso: backend de VulnFollowUp

- **Responsable:** Guillermo (backend: Acceso a Datos + Programación de Servicios y Procesos)
- **Fuentes:** historial de git, PR e issues del repositorio, y las sesiones de diseño

## Resumen

El backend está en fase de diseño. Existe el proyecto Spring Boot generado, sin código propio. Se ha analizado el enunciado y hecho un primer borrador del modelo de datos, que todavía hay que limpiar y validar.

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

Se planteó usar primero PostgreSQL local y añadir Docker después. No se ha configurado nada todavía.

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

| Relación                                  | Tipo | Porqué                                                                                                                                                                                        |
|-------------------------------------------|------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `users` → `roles`                         | N:1  | Usuarios han de tener un rol (se conecta con el ID)                                                                                                                                           |
| `assets` → `users` (responsable)          | N:1  | Un responsable asignado a los inventarios donde hace su respectiva funcion                                                                                                                    |
| `comments` → `users`                      | N:1  | Usuarios documentan a través de comentarios el trabajo que van realizando (tanto en progreso, correción etc)                                                                                  |
| `audit_logs` → `users`                    | N:1  | Usuario está asignado al historial de los cambios para ir documentando todo y que quede un registro                                                                                           |
| `assets` → `providers`                    | N:1  | El inventario enlazado                                                                                                                                                                        |
| `comments` → `vulnerabilities`            | N:1  | Progreso documentado para las vulnerabilidades, sirve de seguimiento del progreso. 1 vulnerabilidad puede tener muchos comentarios con el fin de que el registro sea el mas elaborado posible |
| `vulnerabilities` ↔ `assets`              | N:M  | Los inventarios pueden tener muchas vulnerabilidades a la vez, debe contemplarse esta posibilidad, una misma vulnerabilidad a su vez, puede atacar a varios inventarios.                      |
| `cvss_assessments` - `vulnerabilities`    | 1:1  | Proporciona mas infromación sobre la vulnerabilidad                                                                                                                                           |
| `vulnerabilities` → `users` (responsable) | N:1  | Usuario asignado al chequeo de las vulnerabilidades y su debida intervención para su arreglo                                                                                                  |

### Esquema de las tablas

![Diagrama de tablas y relaciones](diagrama-er.png)

Borrador. Las columnas en rojo son las que hay que quitar. El código para dbdiagram está en [diagrama-er.dbml](diagrama-er.dbml).

### Decisiones tomadas

1. **Una valoración CVSS por vulnerabilidad (1:1).** Alternativa descartada: 1:N con historial. Motivo: el control de versiones de valoraciones es una ampliación (apartado 15, pág. 23).
2. **La clave del proveedor va en `assets`**, porque es el lado de "muchos".
3. **El ADMIN puede leer los comentarios, pero no editarlos**, porque escribiría en nombre de otra persona. Es una regla de permisos del backend.

Pendientes de pasar a `docs/DECISIONES.md`.

### Errores detectados y corregidos

- Poner en `assets` los estados de una vulnerabilidad. Ahora es ACTIVO / INACTIVO.
- Conectar columnas por tener valores parecidos. Una clave foránea apunta a la fila a la que pertenece.
- Conectar los usuarios con el nombre del rol, en vez de con su `id`.

### Pendiente en el modelo

- [ ] Quitar las columnas marcadas como `SOBRA` en el borrador
- [ ] Poner los 4 estados de vulnerabilidad y los 5 niveles de severidad
- [ ] Renombrar `riesgo` a `criticidad` y separar el contrato de la fecha de revisión
- [ ] Decidir qué columnas son obligatorias y cuáles únicas
- [ ] Añadir la columna para `@Version`
- [ ] Unificar el idioma de los nombres (el contrato acuerda JSON en inglés y camelCase)
- [ ] Rehacer el diagrama desde cero con `problema.md`

## Estado de las tareas de backend

| Issue | Estado |
|---|---|
| #6 PostgreSQL y conexión | Sin empezar; entorno revisado |
| #8 Diagrama entidad-relación | En curso; borrador sin validar |
| #7 Contrato de la API | Sin empezar |

## Uso de IA (para `docs/USO_IA.md`)

| Fecha | Persona | Herramienta | Para qué | Qué se revisó o corrigió |
|---|---|---|---|---|
| 24/11/2026 | Guillermo | Claude | Analizar el enunciado, revisar el modelo de datos y completar columnas y conexiones del borrador E-R, dibujar la imagen del diagrama y redactar esta documentación, salvo el porqué de las relaciones | _(completar por Guillermo al rehacer el diagrama)_ |

## Próximos pasos

1. Resolver `problema.md` sin mirar el borrador y comparar.
2. Cerrar el diagrama (#8) y el script SQL.
3. Conectar el backend con PostgreSQL (#6).
4. Preparar el contrato de la API con Jorge y Yoel (#7).
5. Confirmar con el profesor qué cuenta como 60 % en la entrega del 11/12.
6. Registrar las horas en `docs/ipe/horas/guille.csv`, que solo tiene la cabecera.
