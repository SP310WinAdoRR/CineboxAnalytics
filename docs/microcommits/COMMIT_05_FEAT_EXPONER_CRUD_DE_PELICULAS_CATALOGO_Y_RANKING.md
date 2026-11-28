# Microcommit 05

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-28T16:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Integra el CRUD con la vista, la subconsulta y los índices. Agrega reseñas antes de cruzar relaciones.

## Archivos

- `cinebox-api/src/main/java/com/cinebox/peliculas/Pelicula.java`
- `cinebox-api/src/main/java/com/cinebox/peliculas/PeliculaCatalogo.java`
- `cinebox-api/src/main/java/com/cinebox/peliculas/PeliculaController.java`
- `cinebox-api/src/main/java/com/cinebox/peliculas/PeliculaEntrada.java`
- `cinebox-api/src/main/java/com/cinebox/peliculas/PeliculaRepository.java`
- `sql/04_vistas_indices.sql`

## Verificación

```text
$ javac --release 17 -parameters -cp <dependencias del JAR> -d <clases temporales> <fuentes del lote acumulado>
(salida 0)

$ psql -X -v ON_ERROR_STOP=1 -f sql/04_vistas_indices.sql
CREATE VIEW
CREATE INDEX
CREATE INDEX

$ psql -XAt -v ON_ERROR_STOP=1 -c SELECT count(*) FROM v_catalogo_peliculas
25
```
