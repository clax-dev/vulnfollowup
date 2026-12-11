PAQUETE dto/comment

PARA QUÉ SIRVE
-Este paquete contiene las clases de transferencia de datos (DTO) para gestionar los comentarios en el sistema.
Pertenece al endpoint /api/vulnerabilities/{id}/comments.

-Lo consumen los clientes (DI y PMDM). Comentan ADMIN y ANALYST; VIEWER no puede comentar.

DECISIONES
1. Se decidió limitar los campos que rellena el usuario al crear un comentario para evitar que se puedan modificar campos que no deberían ser modificables por el usuario.
   Descartado: recibir la entidad completa (el usuario podría cambiar id, fecha o autor).
2. Se decidió que el usuario que crea el comentario debe estar autenticado para poder crear un comentario,
esto se hace para asegurar que los comentarios sean creados por usuarios válidos y evitar spam
   Descartado: enviar el autor en el Request (se podría comentar en nombre de otro).
3. Un VIEWER no puede comentar, solo ADMIN y ANALYST. Se comprueba en el servidor.


REQUEST Y RESPONSE

- `CommentRequest`: DTO para crear un nuevo comentario.
    - Trae los campos que introduce el usuario al crear un comentario con sus respectivas etiquetas de validación.
      @NotBlank para que el campo no este vacio y @Size para limitar el tamaño del comentario para restringir comentarios largos
      @NotNull para que el campo no pueda venir nulo
    - El resto de campos los rellena el servidor o BD: el id del comentario, la fecha de creación,
      el autor (sale del usuario autenticado) y la vulnerabilidad (llega por la URL, {id}).
    - @Size(max = 500) es una regla de la API: la columna texto es TEXT y no tiene límite en la BD.
    - La regla de seguridad que se aplica es que el usuario debe estar autenticado para poder crear un comentario.

- `CommentResponse`: DTO para devolver la información de un comentario.
    - El usuario sale con el Id del usuario que lo creo en lugar de su nombre porque este nombre se obtiene de la tabla
      de usuarios ya que estan relacionadas en el diagrama entidad-relacion
    - No traen validadores porque son campos que salen del servidor o de la BD y ya vienen validados
    - Instant para la fecha porque es un dato que representa un punto en el tiempo y es mas preciso que un Date
      y es inmutable por lo que una vez creado no se puede modificar, con esto aseguramos la integridad de los datos
      para evitar problemas de concurrencia.
