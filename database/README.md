# Base de datos

Los scripts están en [`backend/sql/`](../backend/sql/), porque el backend los ejecuta al arrancar desde esa carpeta (`spring.sql.init`):

| Script | Qué hace |
|---|---|
| `schema.sql` | Crea las 9 tablas con sus claves, restricciones (`CHECK`, `UNIQUE`) e índices. Se puede ejecutar varias veces (`IF NOT EXISTS`). |
| `data.sql` | Inserta los 3 roles y los 3 usuarios de prueba (contraseñas con hash BCrypt). |
| `demo-data.sql` | Datos de demostración: 6 proveedores, 12 activos y 23 vulnerabilidades con su valoración CVSS. No duplica nada si se ejecuta otra vez. |
| `reset.sql` | Borra todas las tablas. Solo a mano. |

- **Diagrama entidad-relación:** [`backend/documentacion/diagrama-er.png`](../backend/documentacion/diagrama-er.png) (fuente editable: `diagrama-er.dbml`).
- **Motor:** PostgreSQL 16, levantado con `docker compose up -d` desde la raíz (ver README).
- **Ficheros de carga JSON** para el importador: [`data/`](../data/README.md).
