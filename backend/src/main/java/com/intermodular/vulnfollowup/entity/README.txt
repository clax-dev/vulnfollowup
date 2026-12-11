Contructores.
No todas las entidades van a contener e sus constructores todos los atributos, algunos los asignará el backend o la base de datos
inclusive hibernate, por lo que no es necesario que se incluyan en los constructores.
[
    EJEMPLO. ENTIDAD -> vulnerability.java {
    assets, version, status
    }
    Las asignan el backend, la BD o hibernate por lo que no tiene sentido que se incluyan en los constructores, por lo que no se incluyen.
]

Las fechas las asigna automáticamente el backend. Solo se puede ver, no crear.
