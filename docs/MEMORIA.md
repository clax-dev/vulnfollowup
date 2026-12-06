# Memoria técnica del backend (borrador)

Este documento recoge material para la memoria del proyecto. Cuando cerremos cada entrega, lo pasaremos al formato final.
Las decisiones con su fecha y responsable están en [DECISIONES.md](DECISIONES.md); aquí explicamos el *qué* y el *para qué*.

## Dependencias

Todas las versiones las gestiona `spring-boot-starter-parent` (4.1.2), así que no fijamos versiones a mano y evitamos que
dos librerías choquen entre sí.

### Las que usa la aplicación

| Dependencia | Qué es | Para qué la usamos | Alternativa descartada |
|---|---|---|---|
| `spring-boot-starter-webmvc` | Servidor web (Tomcat) y Spring MVC | Exponer la API REST que consumen el cliente de escritorio y la app Android | WebFlux (programación reactiva): más compleja y no la necesitamos |
| `spring-boot-starter-data-jpa` | Spring Data JPA con Hibernate | Guardar y consultar las entidades sin escribir SQL a mano. Los repositorios y las Specifications salen de aquí | JDBC a mano: más código repetido y más riesgo al montar consultas |
| `postgresql` | Driver JDBC de PostgreSQL | Conectar con la base de datos. Solo hace falta al ejecutar (`runtime`) | MySQL o H2. Ver D-001 y D-005 |
| `spring-boot-starter-security` | Spring Security | Login, hash de contraseñas y control de roles (`ADMIN`, `ANALYST`, `VIEWER`) en el servidor | Programar la seguridad a mano: es fácil dejar huecos |
| `spring-boot-starter-validation` | Bean Validation (Hibernate Validator) | Validar los datos que llegan a la API con anotaciones como `@NotBlank` o `@Size` | Validarlo todo con `if` en cada método |
| `spring-boot-devtools` | Herramientas de desarrollo | Reiniciar la aplicación sola al cambiar código. Es `optional` y no va en el `.jar` final | — |

### Las que solo se usan en los tests

`spring-boot-starter-data-jpa-test`, `-security-test`, `-validation-test` y `-webmvc-test` traen JUnit, AssertJ y las
herramientas de Spring para probar cada capa por separado. Llevan `scope test`, así que no entran en la aplicación final.

### Las que solo se usan al compilar

| Herramienta | Qué es | Para qué la usamos | Alternativa descartada |
|---|---|---|---|
| `hibernate-processor` (en `maven-compiler-plugin`) | Generador del metamodelo JPA | Al compilar crea clases como `Vulnerability_` con los campos de cada entidad. En las Specifications escribimos `Vulnerability_.status` en vez de `"status"`, y si alguien renombra un campo el error sale al compilar, no al ejecutar | Dejar los nombres como texto y cubrirlos con un test: el fallo se descubre más tarde. Querydsl: lo mismo, pero con otra librería más |

Nota sobre `hibernate-processor`: va dentro de `annotationProcessorPaths` y no en `<dependencies>` porque, desde Java 23,
el compilador ya no ejecuta los procesadores de anotaciones que encuentra en el classpath si no se declaran a propósito.

## Rendimiento del listado de vulnerabilidades

Decisión relacionada: D-012 en [DECISIONES.md](DECISIONES.md).

Para medir cómo crece el trabajo cuando crecen los datos usamos la notación Big-O. Aquí `n` es el número de
vulnerabilidades que devuelve el listado.

### Consultas a la base de datos

Cada vulnerabilidad de la respuesta lleva sus activos y su valoración CVSS. Si los pidiéramos uno a uno, por cada
vulnerabilidad habría una consulta para los activos y otra para la valoración: `1 + n + n` consultas, es decir,
**O(n)**. Es el llamado problema N+1.

Lo resolvemos con carga en bloque:
- Los activos llegan en la misma consulta del listado (`@EntityGraph` en `VulnerabilityRepository.findAll(spec)`).
- Las valoraciones de todas las vulnerabilidades llegan en una segunda consulta (`findByVulnerabilityIdIn`).

Siempre son **2 consultas**, haya 5 o 500 vulnerabilidades: **O(1)** consultas. Es lo que más importa, porque una
consulta a la BD es miles de veces más lenta que una operación en memoria.

### Unir cada vulnerabilidad con su valoración

Con las dos listas ya en memoria, hay que encontrar la valoración de cada vulnerabilidad.

| Forma | Pasos | Coste |
|---|---|---|
| Recorrer la lista de valoraciones para cada vulnerabilidad | n × n | **O(n²)**, cuadrático |
| Guardar las valoraciones en un `Map` por id y buscar con `get(id)` | n para montar el Map + n búsquedas directas | **O(n)**, lineal |

`map.get(id)` es **O(1)**: el `HashMap` calcula a partir del id en qué posición está el dato y va directo, sin
recorrer nada, así que tarda lo mismo con 10 elementos que con 10.000.

| Vulnerabilidades (n) | Sin Map, O(n²) | Con Map, O(n) |
|---|---|---|
| 50 | 2.500 operaciones | 100 |
| 500 | 250.000 | 1.000 |
| 5.000 | 25.000.000 | 10.000 |

En resumen: el listado hace un número constante de consultas, O(1), y junta los datos en memoria en tiempo
lineal, O(n), gracias al Map. Si el listado creciera mucho, el siguiente paso sería paginarlo.
