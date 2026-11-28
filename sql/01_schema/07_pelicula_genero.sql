-- =============================================================================
-- TABLA 07: PeliculaGenero
-- DESCRIPCIÓN: Tabla intermedia para clasificación multivaluada de géneros por película
-- =============================================================================

CREATE TABLE PeliculaGenero (
    peli_id     INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    peli_genero VARCHAR(50) NOT NULL,
    PRIMARY KEY (peli_id, peli_genero)
);
