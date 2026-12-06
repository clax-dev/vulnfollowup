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
