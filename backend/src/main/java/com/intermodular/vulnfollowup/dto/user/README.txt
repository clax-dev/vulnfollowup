PAQUETE dto/user

PARA QUÉ SIRVE
Endpoint /api/users. Para transportar los distintos usuarios que hay
Sirve para diferenciarlos y poder asignarles a cada uno su rol y permisos correspondientes.

DECISIONES
1. A la hora de la creación solo se introduce usuario y contraseña, dicha contraseña se hashea con BCrypt y se almacena en la base de datos.
2. Se asigna un rol por defecto a cada usuario, que es el de VIEWER.
3. Solo se devuelve el username, el ID y el rol. La contraseña está hasheada almacenada en la BD y solo se utiliza para comparar en el inicio de sesión.
4. Tamaño de la contraseña como mínimo 8 y máximo 72, ya que BCrypt solo tiene en cuenta los primeros 72 BYTES
   (no caracteres) e ignora el resto sin avisar. Una ñ o una letra con tilde ocupan 2 bytes en UTF-8, así que
   una contraseña de 72 caracteres con acentos puede superar el límite: @Size cuenta caracteres, no bytes.
5. Solo el ADMIN puede llamar a /api/users. No tendría sentido que cualquier usuario, sin importar su rol,
   pudiera crear usuarios o ver todos los usuarios. La comprobación del rol se hace en el servidor, nunca en el cliente.

REQUEST Y RESPONSE
REQUEST: Se utiliza para crear un usuario nuevo, se le pasa el usuario y la contraseña.
    ROL asignado por defecto por el backend -> VIEWER
    ID asignado por la BD automáticamente
    toString() sobrescrito para que la contraseña en claro no salga en los logs (igual que LoginRequest).
RESPONSE: Se devuelve el ID, el username y su rol (enum RoleName, igual que en LoginResponse).

RELACION CON OTROS PAQUETES
- auth: LoginRequest usa el mismo límite de username (50) y de password (72).
- asset y vulnerability: apuntan a un usuario solo por id (responsibleId, assigneeId).
