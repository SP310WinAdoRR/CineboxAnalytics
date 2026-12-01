-- Afiches alternativos originales para la edición de cartelera.
\set ON_ERROR_STOP on
BEGIN;
LOCK TABLE PeliculaPoster IN SHARE ROW EXCLUSIVE MODE;

CREATE TEMP TABLE afiches_edicion (titulo text, archivo text, principal boolean) ON COMMIT DROP;
INSERT INTO afiches_edicion VALUES
    ('Inception', '/afiches/inception-1.webp', true),
    ('Inception', '/afiches/inception-2.webp', false),
    ('Parasite', '/afiches/parasite-1.webp', true),
    ('Parasite', '/afiches/parasite-2.webp', false),
    ('El Secreto de sus Ojos', '/afiches/secreto-ojos-1.webp', true),
    ('El Secreto de sus Ojos', '/afiches/secreto-ojos-2.webp', false),
    ('Dune: Part Two', '/afiches/dune-1.webp', true),
    ('Dune: Part Two', '/afiches/dune-2.webp', false),
    ('Dune: Part Two', '/afiches/dune-3.webp', false);

UPDATE PeliculaPoster AS anterior
SET poster_url = edicion.archivo
FROM afiches_edicion edicion JOIN Pelicula p ON p.peli_titulooriginal = edicion.titulo
WHERE edicion.principal AND anterior.peli_id = p.peli_id AND anterior.poster_espredeterminado;

INSERT INTO PeliculaPoster (peli_id, poster_url, poster_espredeterminado)
SELECT p.peli_id, edicion.archivo, edicion.principal
FROM afiches_edicion edicion JOIN Pelicula p ON p.peli_titulooriginal = edicion.titulo
WHERE NOT EXISTS (
    SELECT 1 FROM PeliculaPoster anterior
    WHERE anterior.peli_id = p.peli_id AND anterior.poster_url = edicion.archivo
);
COMMIT;
