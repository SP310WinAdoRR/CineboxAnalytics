# Microcommit 02

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-28T10:15:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Mantiene las 17 tablas y sus restricciones en orden de dependencia.

## Archivos

- `sql/01_create.sql`
- `sql/01_schema/00_drop_tables.sql`
- `sql/01_schema/01_usuario.sql`
- `sql/01_schema/02_auditoria_suscripcion.sql`
- `sql/01_schema/03_pelicula.sql`
- `sql/01_schema/04_productora.sql`
- `sql/01_schema/05_director.sql`
- `sql/01_schema/06_actor.sql`
- `sql/01_schema/07_pelicula_genero.sql`
- `sql/01_schema/08_pelicula_premio.sql`
- `sql/01_schema/09_pelicula_productora.sql`
- `sql/01_schema/10_pelicula_director.sql`
- `sql/01_schema/11_pelicula_elenco.sql`
- `sql/01_schema/12_pelicula_poster.sql`
- `sql/01_schema/13_usuario_pelicula_poster.sql`
- `sql/01_schema/14_review.sql`
- `sql/01_schema/15_usuario_favorita.sql`
- `sql/01_schema/16_lista.sql`
- `sql/01_schema/17_lista_pelicula.sql`

## Verificación

```text
$ psql -X -v ON_ERROR_STOP=1 -f sql/01_create.sql
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
DROP TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE
CREATE TABLE

$ psql -XAt -v ON_ERROR_STOP=1 -c SELECT count(*) AS tablas FROM pg_tables WHERE schemaname='public'
17
```
