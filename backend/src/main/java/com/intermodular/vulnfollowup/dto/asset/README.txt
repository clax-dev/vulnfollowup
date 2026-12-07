PAQUETE dto/asset

PARA QUÉ SIRVE
-Un activo es un elemento de la empresa que puede verse afectado por una vulnerabilidad
(un servidor, una aplicación, una base de datos...). Pertenece al endpoint /api/assets.

-Lo consumen los clientes (DI y PMDM). Crean y editan ADMIN y ANALYST; todos los roles pueden consultarlo.

DECISIONES
1. Un objeto de entrada (Request) y otro de salida (Response), porque un activo se crea, se edita y se consulta
   Descartado: usar la entidad Asset directamente, el cliente podría cambiar campos que no le tocan
   y se expondría la estructura interna de la BD
2. Un solo Request para crear y editar porque los campos son los mismos
   Descartado: un Request para crear y otro para editar, duplicaría los mismos campos
3. El responsable y el proveedor van solo como id (responsibleId, providerId), no como objeto completo
   Descartado: devolver el objeto completo, se devolverían datos de más (por ejemplo, el hash de la
   contraseña del usuario) y se cargarían relaciones LAZY sin querer


REQUEST Y RESPONSE

- `AssetRequest`: lo que el cliente ENVÍA al crear o editar un activo.
    - Lleva solo lo que el usuario puede rellenar: name, type, environment, status,
      responsibleId y providerId (opcional).
    - No lleva id: al crear lo genera la BD y al editar llega por la URL (PUT /api/assets/{id}).
    - Tiene las validaciones (@NotBlank, @Size, @Positive) para rechazar datos incorrectos
      con un 400 antes de llegar al service. El controller las activa con @Valid.
    - status es opcional: si llega null, el service deja ACTIVE.

- `AssetResponse`: lo que el backend DEVUELVE al cliente.
    - Lleva el id y los mismos campos que el Request, con los mismos nombres:
      el cliente ve un único contrato.
    - No lleva anotaciones de validación: se construye desde la entidad, que ya es un dato
      fiable (validado al entrar y protegido por las restricciones de la BD).
    - providerId es null si el activo es propio (no depende de ningún proveedor TIC).
