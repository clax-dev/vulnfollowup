REPOSITORY

Es la capa que habla con la base de datos. Creamos un repositorio por cada entidad que necesitemos consultar o guardar.
Solo escribimos la interfaz (extendiendo JpaRepository) y Spring Data JPA genera la implementación al arrancar: ya trae
save, findById, findAll, delete... Si añadimos un método como findByUsername, Spring deduce la consulta a partir del nombre.
Después Hibernate es quien traduce esa consulta a SQL y la ejecuta.

Lo organizamos por datos: una entity -> un repository.

SPECIFICATIONS -> ¿Por qué?
    .PROBLEMA: Cada consulta es, en el fondo, un filtro sobre los datos. El listado de vulnerabilidades se puede filtrar por
     estado, severidad, activo, responsable y rango CVSS, y el usuario puede usar cualquier combinación. Con 5 filtros opcionales
     salen 32 combinaciones, y si hiciéramos un método findBy... para cada una el código se repetiría muchísimo y sería muy difícil
     de mantener.

    .SOLUCIÓN: Usamos SPECIFICATIONS, que son condiciones del WHERE guardadas como objetos Java. Normalmente el WHERE es texto
     dentro de la consulta y no se puede reutilizar. Al ser un objeto, podemos guardarlo en una variable, meterlo en una lista
     y juntarlo con otros (allOf los une con AND).

     En VulnerabilitySpecifications cada método es un filtro, y filter() añade solo los que llegan rellenos. Después llamamos a
     vulnerabilityRepository.findAll(spec) y Spring monta una única consulta con esas condiciones. Si no llega ningún filtro,
     devuelve todas.

     Para poder hacer findAll(spec), VulnerabilityRepository extiende también JpaSpecificationExecutor.

     Si mañana hay que añadir un filtro nuevo, basta con un método más, sin tocar los demás.

    .ALTERNATIVAS DESCARTADAS:
     - Un método findBy... por combinación: 32 métodos casi iguales.
     - Un @Query con "(:status IS NULL OR v.status = :status)": funciona, pero se vuelve una consulta larga y difícil de mantener,
       y en PostgreSQL los parámetros nulos a veces dan errores de tipo.
     - Querydsl: hace lo mismo, pero añade una dependencia y generación de código. Para 5 filtros no compensa.


DECISIONES.
    1. REPOSITORIOS SOLO CRUD: AssetRepository y ProviderRepository.
       Están vacíos por dentro, pero heredan de JpaRepository todo lo básico: save, findById, findAll, deleteById...
       No necesitan nada más porque sus listados no llevan filtros y siempre buscamos por id.
       Si se borra un proveedor no hace falta comprobar nada antes: la BD deja a sus activos sin proveedor (ON DELETE SET NULL).

    2. REPOSITORIOS CON MÉTODOS PROPIOS: los métodos heredados solo buscan por id o traen todo. Cuando hay que buscar,
       agrupar o filtrar por otra cosa, añadimos el método:
       - AppUserRepository: findByUsername para el login (trae también el rol, que hace falta para el token)
         y existsByUsername para no repetir nombres al crear usuarios.
       - RoleRepository: findByName, para dar el rol VIEWER a los usuarios nuevos. Buscamos por nombre y no por id
         porque el id depende del orden en que se insertaron los roles.
       - CommentRepository: findByVulnerabilityIdOrderByCreatedAtAsc, los comentarios de una vulnerabilidad en orden.
       - VulnerabilityRepository: existsByIdentifier para no repetir un CVE, countByStatus para el dashboard
         y findAll(spec) para el listado con filtros (por eso extiende también JpaSpecificationExecutor).
       - CvssAssessmentRepository: findByVulnerabilityId devuelve un Optional y no una List, porque cada vulnerabilidad
         tiene una valoración o ninguna (la columna es UNIQUE). countBySeverity es para el dashboard.
       - AuditLogRepository: findByEntityAndRecordIdOrderByCreatedAtAsc, el historial de cambios de un registro.
         Casi no tiene lecturas porque la auditoría sobre todo se escribe: el Service guarda un registro en cada cambio,
         dentro de la misma transacción, así que si el cambio falla la auditoría también se deshace.

    3. SEVERIDAD Y RANGO CVSS EN UN SOLO MÉTODO (cvssMatches): al principio eran dos métodos, hasSeverity y scoreBetween,
       y cada uno lanzaba su propia subconsulta. Pero los dos datos están en la misma fila de cvss_assessments, porque
       cada vulnerabilidad tiene una sola valoración. Los juntamos para que la BD haga una sola subconsulta y para que todo
       el filtro CVSS quede en un único sitio. Lo único que perdemos es poder usar hasSeverity por separado, y hoy nadie lo usa.
