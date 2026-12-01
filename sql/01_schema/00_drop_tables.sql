-- =============================================================================
-- ARCHIVO: 01_schema/00_drop_tables.sql
-- DESCRIPCIÓN: Eliminación idempotente de tablas en orden inverso de dependencias
-- =============================================================================

DROP TABLE IF EXISTS ListaPelicula CASCADE;
DROP TABLE IF EXISTS Lista CASCADE;
DROP TABLE IF EXISTS UsuarioFavorita CASCADE;
DROP TABLE IF EXISTS Review CASCADE;
DROP TABLE IF EXISTS UsuarioPeliculaPoster CASCADE;
DROP TABLE IF EXISTS PeliculaPoster CASCADE;
DROP TABLE IF EXISTS PeliculaElenco CASCADE;
DROP TABLE IF EXISTS PeliculaDirector CASCADE;
DROP TABLE IF EXISTS PeliculaProductora CASCADE;
DROP TABLE IF EXISTS PeliculaPremio CASCADE;
DROP TABLE IF EXISTS PeliculaGenero CASCADE;
DROP TABLE IF EXISTS Actor CASCADE;
DROP TABLE IF EXISTS Director CASCADE;
DROP TABLE IF EXISTS Productora CASCADE;
DROP TABLE IF EXISTS Pelicula CASCADE;
DROP TABLE IF EXISTS AuditoriaSuscripcion CASCADE;
DROP TABLE IF EXISTS UsuarioCredencial CASCADE;
DROP TABLE IF EXISTS Usuario CASCADE;
