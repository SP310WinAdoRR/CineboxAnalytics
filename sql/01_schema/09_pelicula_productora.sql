-- =============================================================================
-- TABLA 09: PeliculaProductora
-- DESCRIPCIÓN: Relación N:N entre Pelicula y Productora (ON DELETE RESTRICT en catálogo)
-- =============================================================================

CREATE TABLE PeliculaProductora (
    peli_id INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    prod_id INT NOT NULL REFERENCES Productora(prod_id) ON DELETE RESTRICT,             -- RN-13 (Protección catálogo)
    PRIMARY KEY (peli_id, prod_id)
);
