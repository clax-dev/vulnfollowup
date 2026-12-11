# Preparación de la defensa: preguntas técnicas

Preguntas que el tribunal puede hacer sobre el backend, con la respuesta corta y dónde está en el código.
Se va completando a medida que avanza el proyecto.

## Transacciones y concurrencia

### ¿El bloqueo optimista y el rollback son lo mismo?
No. Resuelven problemas distintos, pero se apoyan en la misma base: `@Transactional`.

| | Bloqueo optimista | Rollback |
|---|---|---|
| Problema | Dos usuarios editan la misma fila a la vez | Una operación con muchos pasos falla a la mitad |
| Qué evita | Que uno pise el cambio del otro (*lost update*) | Que se quede guardada solo una parte |
| Herramienta | `@Version` + comprobación de la version | `@Transactional` + lanzar una excepción |
| Módulo | PSP (concurrencia) | AD (transacciones) |

En `VulnerabilityService.update()` se ven los dos juntos: si la version no coincide se lanza `ConflictException`
y, como el método es `@Transactional`, Spring deshace todo lo que se hubiera cambiado.

En la importación JSON es el mismo mecanismo a lo grande: si falla la vulnerabilidad 3 de 20, se deshacen también la 1 y la 2.

### ¿Cómo se demuestra que el bloqueo optimista funciona?
Con el test `LostUpdateTest` (`backend/src/test/java/.../service/LostUpdateTest.java`), que se ejecuta en cada PR del backend (CI).
Simula a dos usuarios con dos hilos de un `ExecutorService` que editan la misma vulnerabilidad a la vez.
Una `CyclicBarrier` obliga a que los dos lean antes de que ninguno escriba: así el choque ocurre siempre, no por casualidad.

| Caso | Qué hace | Resultado |
|---|---|---|
| Sin protección | Los dos leen la descripción y la guardan con un `UPDATE` normal | Los dos `UPDATE` "funcionan" (1 fila cada uno), pero en la BD solo queda uno de los dos cambios: el otro se pierde **sin ningún error** |
| Con `@Version` | Los dos leen la vulnerabilidad (con su version) y llaman a `VulnerabilityService.update()` | Uno guarda y el otro recibe un conflicto (409 en la API). La version sube una sola vez |

El rechazo puede llegar de dos sitios, y el test acepta los dos:
- `ConflictException`: el segundo usuario llega cuando el primero ya ha guardado, y `checkVersion()` ve que su version es antigua.
- `ObjectOptimisticLockingFailureException`: los dos pasan `checkVersion()` a la vez. Hibernate guarda con `UPDATE ... WHERE id = ? AND version = ?`; PostgreSQL hace esperar al segundo hasta que el primero termina y, entonces, su `UPDATE` no encuentra ninguna fila con esa version. `GlobalExceptionHandler` la convierte también en un 409.

### ¿Cualquier excepción provoca rollback?
No. Por defecto, Spring solo hace rollback con las `RuntimeException` (y los `Error`).
Con una excepción *checked*, como `IOException`, hace commit, salvo que se indique con `@Transactional(rollbackFor = ...)`.
Por eso nuestras excepciones (`ResourceNotFoundException`, `InvalidRequestException`, `ConflictException`) extienden `RuntimeException`.

### Si la importación se ejecuta en otro hilo, ¿dónde va el `@Transactional`?
En el método que se ejecuta dentro del hilo trabajador. La transacción va ligada al hilo que la abre:
si se pone en el método que lanza la tarea al `ExecutorService`, el hilo trabajador corre sin transacción.

### ¿Por qué el importador va en su propio servicio y no dentro de `VulnerabilityService`?
Porque Spring aplica `@Transactional` a través de un proxy que envuelve el servicio.
Si un método llama a otro de la misma clase con `this.metodo()`, la llamada no pasa por el proxy
y la anotación no tiene efecto. Con un servicio aparte, la llamada sí pasa por el proxy.

## Seguridad

### ¿Por qué un login con los campos vacíos devolvía 401 y no 400?
Porque el 400 se tapaba con un 401. Hay una segunda petición interna que el cliente no ve:

1. `POST /api/auth/login` está abierto, así que la petición entra.
2. `@Valid` detecta los campos vacíos y se produce un error 400.
3. Spring Boot reenvía internamente la petición a `/error` para montar la respuesta del error.
4. Ese reenvío vuelve a pasar por la seguridad. `/error` no estaba permitido y el usuario no tiene token: 401.
5. El 401 sustituye al 400 y es lo que recibe el cliente.

No era un agujero de seguridad (un 401 es "no entras"), sino un código de error equivocado que despista al cliente.

Solución aplicada (`SecurityConfig`): `dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()`.
Deja pasar solo los reenvíos internos de error, no a quien pida `/error` directamente desde fuera.

Alternativa más larga y escalable: un manejador global de errores (`@RestControllerAdvice`) que responda el error
directamente, en JSON, sin reenviar a `/error`. Las dos soluciones se complementan: el manejador cubre los errores
conocidos y el permiso del reenvío cubre los que se le escapen.
> El manejador global lo implementa el backend. Pendiente para Jorge: estudiarlo, para saber qué errores recibe su cliente y en qué formato.

### ¿Qué diferencia hay entre 401 y 403?
- **401 (autenticación):** no sabemos quién eres. Sin token, token caducado o contraseña incorrecta.
- **403 (autorización):** sabemos quién eres, pero tu rol no te permite hacerlo. Por ejemplo, un VIEWER que intenta registrar una vulnerabilidad.

### ¿Por qué JWT y no sesión?
Con sesión, el servidor guarda quién eres y el cliente manda una cookie. Con JWT, quién eres y tu rol van dentro
del token, firmado, y el servidor no guarda nada. El navegador gestiona las cookies solo, pero en Android hay que programarlo;
el token va en una cabecera (`Authorization: Bearer ...`) que la SPA y la app Android envían igual.

### ¿Por qué está desactivado CSRF?
El ataque CSRF aprovecha que el navegador manda las cookies automáticamente a la web que las creó.
Nuestro token va en una cabecera que el cliente pone a mano, así que una web maliciosa no puede hacer que se envíe solo.
