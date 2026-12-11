# Informe de digitalización · VulnFollowUp

> Estado: **borrador para la entrega 1**: índice y diagrama de flujo de datos. Se completa en la entrega 2.

## Índice

1. Contexto: cómo gestiona hoy una pyme sus vulnerabilidades
2. Proceso digitalizado: qué cambia con VulnFollowUp
3. Diagrama de flujo de datos
4. Tecnologías habilitadoras usadas (nube, API REST, movilidad, CI/CD)
5. Datos: qué se guarda, dónde y quién puede verlos
6. Seguridad y cumplimiento (RGPD, NIS2, ENS)
7. Impacto en la organización: tiempos, trazabilidad y toma de decisiones
8. Riesgos de la digitalización y cómo se mitigan
9. Conclusiones

## 1. Contexto (resumen)

Sin una herramienta, las vulnerabilidades llegan por correo, por informes en PDF de los escáneres o por avisos de los proveedores, y se apuntan en una hoja de cálculo compartida. No queda claro cuál es más urgente, quién la tiene asignada ni cuándo se cerró, y no hay rastro de quién cambió qué.

## 2. Proceso digitalizado (resumen)

| Antes (manual) | Con VulnFollowUp |
|---|---|
| Correos e informes sueltos | Alta en la app o importación masiva desde JSON |
| Prioridad "a ojo" | Puntuación CVSS y severidad calculada automáticamente |
| Hoja de cálculo sin control de versiones | Ciclo de vida con estados y bloqueo optimista (nadie pisa el cambio de otro) |
| No se sabe quién cambió qué | Registro de auditoría de cada cambio |
| Solo desde el ordenador de la oficina | Web y app Android, con permisos por rol |

## 3. Diagrama de flujo de datos

```mermaid
flowchart LR
    ESC["Escáner de vulnerabilidades<br/>(fichero JSON)"] -->|importación masiva| API
    ANA(["Analista"]) -->|alta, valoración CVSS,<br/>cambio de estado| WEB
    ADM(["Administrador"]) -->|activos, proveedores<br/>y usuarios| WEB
    LEC(["Lector"]) -->|consulta| AND
    WEB["Cliente web<br/>Ionic React · Vercel"] <-->|HTTPS · JSON · JWT| API
    AND["App Android<br/>Kotlin"] <-->|HTTPS · JSON · JWT| API
    API["API REST<br/>Spring Boot"] <-->|JPA| BD[("PostgreSQL")]
    API -->|cada cambio| AUD[("Registro de auditoría")]
    API -->|informe de errores<br/>de la importación| ANA
    PROV["Proveedores TIC"] -.->|avisos y contratos| ADM
```

**Cómo leerlo:**
- Las personas (óvalos) nunca tocan la base de datos directamente: todo pasa por la API, que comprueba **quién es** (token JWT) y **qué puede hacer** (su rol).
- Los dos clientes (web y Android) hablan con la API igual: HTTPS y JSON.
- Cada cambio deja un rastro en el registro de auditoría.
- La importación desde escáneres entra en bloque y, si una parte falla, se deshace entera (*rollback*) y se devuelve un informe de errores.

## Para la entrega 2

- Completar los apartados 4 a 9.
- Añadir medidas reales del impacto: tiempo de alta manual frente a importación, y tiempo medio de remediación por severidad.
