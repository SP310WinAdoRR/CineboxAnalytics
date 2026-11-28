-- =============================================================================
-- TABLA 10: PeliculaDirector
-- DESCRIPCIÓN: Relación N:N entre Pelicula y Director (ON DELETE RESTRICT en catálogo)
-- =============================================================================

CREATE TABLE PeliculaDirector (
    peli_id INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    dir_id  INT NOT NULL REFERENCES Director(dir_id) ON DELETE RESTRICT,                -- RN-13 (Protección catálogo)
    PRIMARY KEY (peli_id, dir_id)
);
