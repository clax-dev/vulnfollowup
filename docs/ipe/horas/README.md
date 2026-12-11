# Registro de horas

Un fichero por persona (`jorge.csv`, `guille.csv`, `yoel.csv`), para que nunca haya conflictos al editarlos a la vez.

## Cómo se rellena
- Una fila por cada sesión de trabajo, **el mismo día** que trabajas.
- Se sube en el **mismo PR** de la tarea. Si no hay PR (una reunión, por ejemplo), en la rama del acta.
- Las horas en decimal: `1.5` = hora y media.
- Si la fila tiene comas en el texto, ponlo entre comillas.

```csv
fecha,issue,tarea,horas
2026-11-12,#10,Reunión inicial y montaje del repo,2
2026-11-13,#4,Crear proyecto Ionic,1.5
```

## Para qué sirve
- **IPE:** el presupuesto se calcula con las horas por perfil × coste por hora.
- **Memoria:** demuestra el reparto del trabajo entre los tres.

Para sumar las horas, se abre el CSV con Excel o con Google Sheets.
