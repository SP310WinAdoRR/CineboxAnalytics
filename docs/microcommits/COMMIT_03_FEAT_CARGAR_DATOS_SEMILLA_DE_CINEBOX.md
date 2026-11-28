# Microcommit 03

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-28T11:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Deja datos reproducibles para probar las funcionalidades.

## Archivos

- `sql/02_datos.sql`
- `sql/02_data/01_seed_usuario.sql`
- `sql/02_data/02_seed_auditoria_suscripcion.sql`
- `sql/02_data/03_seed_pelicula.sql`
- `sql/02_data/04_seed_productora.sql`
- `sql/02_data/05_seed_director.sql`
- `sql/02_data/06_seed_actor.sql`
- `sql/02_data/07_seed_pelicula_genero.sql`
- `sql/02_data/08_seed_pelicula_premio.sql`
- `sql/02_data/09_seed_pelicula_productora.sql`
- `sql/02_data/10_seed_pelicula_director.sql`
- `sql/02_data/11_seed_pelicula_elenco.sql`
- `sql/02_data/12_seed_pelicula_poster.sql`
- `sql/02_data/13_seed_usuario_pelicula_poster.sql`
- `sql/02_data/14_seed_review.sql`
- `sql/02_data/15_seed_usuario_favorita.sql`
- `sql/02_data/16_seed_lista.sql`
- `sql/02_data/17_seed_lista_pelicula.sql`

## Verificación

```text
$ psql -X -v ON_ERROR_STOP=1 -f sql/02_datos.sql
INSERT 0 25
INSERT 0 22
INSERT 0 25
INSERT 0 22
INSERT 0 25
INSERT 0 30
INSERT 0 45
INSERT 0 25
INSERT 0 30
INSERT 0 27
INSERT 0 45
INSERT 0 35
INSERT 0 24
INSERT 0 110
INSERT 0 60
INSERT 0 22
INSERT 0 105

$ psql -XAt -v ON_ERROR_STOP=1 -c SELECT count(*) AS peliculas FROM pelicula
25
```
