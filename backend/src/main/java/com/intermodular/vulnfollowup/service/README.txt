SERVICE

Es la capa de la lógica de negocio. Se sitúa entre el controller y el repository:

    Controller  -> recibe la petición HTTP y devuelve la respuesta. No decide nada, solo delega en el service.
    Service     -> aplica las reglas de negocio, abre la transacción y escribe la auditoría.
    Repository  -> lee y guarda en la base de datos.

El service recibe y devuelve DTOs (Request / Response). Por dentro trabaja con las entidades, pero la entidad nunca
sale del service: así el cliente no ve campos internos y podemos cambiar la BD sin romper la API.

No hay un service por tabla, sino uno por cada cosa que pide el usuario (caso de uso). Un service puede usar varios
repositories, y hay entidades que no tienen service propio:
    - CvssAssessment: nunca se valora suelta, siempre como parte de una vulnerabilidad -> la gestiona VulnerabilityService.
    - Role: solo se usa para dar un rol al usuario.
    - AuditLog: la escriben los demás services en cada cambio.

Cuándo hace falta un service:
    1. Hay un recurso que expone la API (/api/providers, /api/assets...).
    2. Hay reglas de negocio (coherencia CVSS, min <= max, el camino de los estados...).
    3. Hay que guardar en varios repositories a la vez y que se guarde todo o nada (transacción).
    4. Es una tarea con entidad propia (login, dashboard, importación JSON).

Orden de construcción: repository -> service -> controller. El controller recibe el service en su constructor,
así que sin service no compila.


CONVERSIÓN ENTIDAD -> DTO -> ¿Dónde?
    .PROBLEMA: Cada service tiene que convertir la entidad en su DTO de respuesta antes de devolverla. Y algunas respuestas
     las construyen varios services: VulnerabilityResponse la necesitan VulnerabilityService, el informe por proveedor de
     ProviderService y la importación JSON. AssetResponse la necesitan AssetService y ProviderService (los proveedores se
     listan con sus activos). Si cada service hace su propia conversión, el mismo código se repite en varios sitios, y si
     mañana añadimos un campo hay que acordarse de cambiarlo en todos.

    .SOLUCIÓN: Cada DTO de respuesta tiene un método estático from() que recibe la entidad y devuelve el DTO:

        ProviderResponse.from(provider)

     La conversión está en un único sitio y cualquier service puede usarla. No añade archivos nuevos, y el DTO ya conocía
     el paquete entity porque usa sus enums.

    .ALTERNATIVAS DESCARTADAS:
     - Un método privado toResponse() dentro de cada service: es lo más simple, pero solo lo puede usar ese service.
       Cuando otro service necesita la misma respuesta, toca copiar el código.
     - Una clase Mapper por recurso (ProviderMapper, AssetMapper...): también evita repetir código, pero añade un archivo
       por recurso sin ganar nada, porque nuestras conversiones solo copian datos. Lo usaríamos si una conversión tuviera
       que consultar un repository para completarse.

     Aunque no tengamos una capa de mappers, from() hace ese mismo papel: es nuestro mapper, solo que vive dentro del DTO
     en vez de en una clase aparte. Copia los campos de la entidad en el DTO, y el DTO decide qué campos ve el cliente
     (si la entidad tiene la contraseña y el DTO no, la contraseña no sale). from() no va a la BD: los datos ya los ha
     traído antes el repository. A este tipo de método estático que construye un objeto se le llama static factory
     method, como List.of() o LocalDate.of() en Java.


DECISIONES.
    1. CONVERSIÓN CON from() EN EL DTO: elegimos el método estático en cada Response porque las mismas respuestas se
       construyen desde varios services, y así un cambio se hace una sola vez. Si alguna conversión se complica, solo
       esa pasaría a un Mapper.
