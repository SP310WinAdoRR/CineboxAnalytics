# Evidencia del rollback desde la interfaz

Ejecutar en una base de pruebas con datos semilla. Desde **Listas**, crear una lista pública para el usuario 1 con las películas 1 y 2. Registrar el HTTP 201, el ID retornado y el detalle en el orden original.

Ejecutar `sql/05_verificar_rollback.sql`. Luego crear **Lista prueba rollback** con las películas 1 y 9999 y observar el HTTP 409. Ejecutar de nuevo el mismo SQL.

| Comprobación | Resultado observado |
| --- | --- |
| HTTP 201 y detalle de la lista válida | Pendiente de capturar en entorno con Java 17 y Maven (`mvn spring-boot:run`) |
| Cabeceras y detalles en base semilla (`sql/05_verificar_rollback.sql`) | `22` cabeceras (`lista`) y `105` detalles (`listapelicula`) verificados en PostgreSQL 18.6 |
| HTTP 409 y mensaje de la interfaz | Pendiente de capturar en entorno con Java 17 y Maven |
| Cabeceras y detalles después del error | Pendiente de medir tras la petición HTTP 409 en vivo |
| Filas con el título `'Lista prueba rollback'` | `0` filas en base semilla limpia |

Adjuntar capturas que muestren los resultados y conservar el estado del conjunto de datos durante la comparación.
