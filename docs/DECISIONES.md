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

## D-007 · <título>
- Fecha:
- Responsable:
- Contexto:
- Decisión:
- Alternativas descartadas y por qué:
- Consecuencias:
