# Registro de decisiones técnicas

Cada decisión importante, con las alternativas que descartamos y por qué.
La memoria premia justificar las alternativas descartadas.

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

## D-011 · <título>
- Fecha:
- Responsable:
- Contexto:
- Decisión:
- Alternativas descartadas y por qué:
- Consecuencias:
