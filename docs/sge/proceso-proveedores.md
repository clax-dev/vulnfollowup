# Proceso de gestión de proveedores TIC (BPMN)

![Diagrama BPMN del proceso de gestión de proveedores TIC](proceso-proveedores.png)

- **Fichero editable:** [`proceso-proveedores.bpmn`](proceso-proveedores.bpmn). Se abre en https://demo.bpmn.io (arrastrando el fichero) o en Camunda Modeler.
- **Imagen:** [`proceso-proveedores.svg`](proceso-proveedores.svg) (vectorial) y `proceso-proveedores.png`.

## Participantes (calles)

| Calle | Qué hace |
|---|---|
| Responsable de IT / compras | Da de alta al proveedor, firma el contrato y, si hace falta, lo da de baja |
| Responsable de seguridad | Evalúa la criticidad, exige requisitos de seguridad y hace la revisión periódica |

## Paso a paso

1. **Inicio:** la empresa necesita un servicio TIC (alojamiento, software, soporte…).
2. **Registrar el proveedor y el servicio** que va a prestar.
3. **Evaluar la criticidad:** ¿accede a datos personales o sensibles? ¿Presta un servicio crítico para el negocio? ¿Tiene acceso a nuestros sistemas?
4. **¿Criticidad alta?**
   - **Sí:** se le exigen requisitos de seguridad (cláusulas de confidencialidad, notificación de incidentes, certificaciones como ISO 27001 o ENS).
   - **No:** pasa directamente al contrato.
5. **Firmar el contrato** con SLA (niveles de servicio) y cláusulas de seguridad.
6. **Dar de alta en VulnFollowUp** con su criticidad y los activos que presta o a los que accede. Desde ese momento, sus vulnerabilidades quedan asociadas al proveedor.
7. **Revisión periódica** (evento de temporizador): cada 6 meses si la criticidad es alta y cada 12 meses en el resto. La próxima fecha se guarda en el proveedor (`reviewDate`).
8. **Revisar** incidentes, vulnerabilidades abiertas de sus activos y cumplimiento del contrato.
9. **¿Sigue cumpliendo?**
   - **Sí:** vuelve a esperar a la siguiente revisión (el proceso se repite mientras dure la relación).
   - **No:** se da de baja y se migra el servicio a otro proveedor. **Fin.**

## Relación con la aplicación

- El alta (paso 6) se hace en la API con `POST /api/providers`, y los activos se asocian al proveedor.
- La revisión (paso 8) se apoya en el listado de vulnerabilidades filtrado por los activos del proveedor.

## Para febrero (entrega 2)

- **Regla "proveedor en riesgo":** se marca automáticamente si tiene vulnerabilidades críticas abiertas fuera de plazo o si se ha pasado la fecha de revisión.
- **Informe por proveedor:** vulnerabilidades abiertas por severidad, tiempo medio de remediación y fecha de la próxima revisión.
