PAQUETE dto/dashboard

PARA QUÉ SIRVE
-Devuelve un resumen de las vulnerabilidades, indica el total, las vulnerabilidades especificas por severidad y
por estado y sin evaluar (sin CVSS). Pertenece al endpoint /api/dashboard/summary.

-Lo consume la parte de la app, es decir del frontend, y lo pueden ver todos los roles ya que es un resumen de todas las vulnerabilidades.

DECISIONES
1. No request porque el usuario no introduce nada, solo quiere ver el resumen de todas las vulnerabilidades
   Descartado: Que el cliente introduzca o modifique el resumen dashboard, no tendria sentido
2. Devuelve un recuento en lugar de una lista para no proporcionar datos innecesarios
   Descartado: Mostrar mas datos de los necesarios para el resumen
3. Utilizamos Map para la escalabilidad y no un objeto con atributos fijos para cada severidad
   Descartado: Establecer un objeto con atributos fijos
4. unassessed (long) para contar aquellas vulnerabilidades que no tienen CVSS, es decir, que no estan evaluadas
   Descartado: No especificar aquellas que no tienen CVSS ya que hay que indicarlo en el resumen
5. Los recuentos son Long porque COUNT(*) en JPQL devuelve Long; así no hay que convertir
   Descartado: Integer, obligaría a convertir cada resultado y mezclaría tipos con los totales (long)


REQUEST Y RESPONSE

- No hay Request:
    - Se llama con el metodo HTTP GET al endpoint /api/dashboard/summary y no requiere parámetros.

- `DashboardSummaryResponse`:
    - totalVulnerabilities: el total de todas las vulnerabilidades, sin diferenciar
    - totalVulnerabilitiesBySeverity:
        - Clave: severidad (NONE, LOW, MEDIUM, HIGH, CRITICAL)
        - Valor: número de vulnerabilidades con esa severidad
    - totalVulnerabilitiesByStatus:
        - Clave: estado (OPEN, PENDING_REMEDIATION, RESOLVED, CLOSED)
        - Valor: número de vulnerabilidades con ese estado
    - unassessed:
        - Número de vulnerabilidades que no tienen CVSS, es decir, que no están evaluadas
        - Por eso la suma de totalVulnerabilitiesBySeverity + unassessed = totalVulnerabilities
