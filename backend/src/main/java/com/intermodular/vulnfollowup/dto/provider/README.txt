PAQUETE dto/provider

PARA QUÉ SIRVE
-Un proveedor TIC es una empresa externa que presta un servicio del que dependen
 activos (marco DORA). Endpoint /api/providers.
-Lo consumen DI y PMDM. Crean y editan: <ROLES, ANALYST y ADMIN>; todos los roles consultan.

DECISIONES
1. Request + Response separados (mismo motivo que en asset)
   Descartado: exponer la entidad Provider
2. Un solo Request para crear y editar: los campos son los mismos
   Descartado: ProviderCreateRequest + ProviderUpdateRequest
3. La criticidad viaja como enum (LOW/MEDIUM/HIGH); Jackson rechaza otro valor con un 400
   Descartado: String libre, habría que validarlo a mano y podría chocar con el CHECK de la BD
4. Las validaciones del Request copian las restricciones de schema.sql (longitudes, NULL)
   Descartado: validar solo en la BD, el error llegaría como 500 en vez de 400

REQUEST Y RESPONSE
- ProviderRequest: lo que el cliente ENVÍA.
    - Campos: business, service, criticality (obligatorios);
      contract, contact, reviewDate (opcionales).
    - Sin id: lo genera la BD o llega por la URL (PUT /api/providers/{id}).
    - reviewDate con @PastOrPresent: una revisión no puede ser futura.
- ProviderResponse: lo que el backend DEVUELVE.
    - id + los mismos campos y nombres que el Request.
    - Sin validaciones: se construye desde la entidad, que ya es un dato fiable.

RELACIÓN CON OTROS PAQUETES
- AssetRequest/AssetResponse apuntan a un proveedor solo por providerId.
