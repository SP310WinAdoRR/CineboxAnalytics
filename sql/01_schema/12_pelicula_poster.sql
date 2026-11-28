-- =============================================================================
-- TABLA 12: PeliculaPoster
-- DESCRIPCIÓN: Catálogo de afiches oficiales y alternativos asociados a cada película
-- =============================================================================

CREATE TABLE PeliculaPoster (
    poster_id               SERIAL PRIMARY KEY,
    peli_id                 INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    poster_url              VARCHAR(255) NOT NULL,
    poster_esPredeterminado BOOLEAN NOT NULL DEFAULT FALSE
);
