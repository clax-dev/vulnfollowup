PAQUETE dto/auth

PARA QUÉ SIRVE
-Objetos del endpoint POST /api/auth/login. No corresponden a una tabla propia: el login
LEE la tabla users (usuario y hash de la contraseña) y, a través de ella, la tabla roles.
Nada de este paquete se guarda en la BD.

-Lo consumen los clientes (DI y PMDM) y lo usan todos los roles, porque todos tienen que iniciar sesión.

DECISIONES
1. La contraseña viaja en claro solo en esta petición (por HTTPS). El service la compara
   con el hash guardado (BCrypt) y nunca la guarda ni la escribe en logs
   Descartado: guardar o registrar la contraseña en claro
2. toString() sobrescrito en el Request y en el Response para ocultar la contraseña y el token
   Descartado: el toString() automático del record, que los escribiría completos en los logs
3. Si el login falla no se devuelve un LoginResponse: el controller responde 401 con un mensaje
   genérico ("credenciales incorrectas"), igual si el usuario no existe que si la contraseña está mal
   Descartado: mensajes distintos para cada caso, revelarían qué usuarios existen


REQUEST Y RESPONSE

- `LoginRequest`: lo que el cliente ENVÍA para iniciar sesión.
    - username y password, los dos obligatorios (@NotBlank).
    - etiquetas @Size: username hasta 50 (tamaño de la columna usuario) y password hasta 72
      (límite de BCrypt), para rechazar textos anómalos antes de llegar al service.

- `LoginResponse`: lo que el backend DEVUELVE si las credenciales son correctas.
    - token: el JWT firmado. El cliente lo manda en cada petición en la cabecera Authorization: "Bearer {token}".
    - tokenType: siempre "Bearer".
    - expiresIn: segundos que dura el token (60 minutos, jwt.expiration-minutes). Pasado ese tiempo,
      el servidor responde 401 y el cliente tiene que volver a hacer login.
    - username y role: para que el cliente muestre el nombre y oculte opciones según el rol.
      Ocultar botones es solo comodidad: el permiso real se comprueba SIEMPRE en el servidor.
    - Nunca lleva la contraseña ni su hash.
