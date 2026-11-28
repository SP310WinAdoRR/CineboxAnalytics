-- =============================================================================
-- TABLA 11: PeliculaElenco
-- DESCRIPCIÓN: Relación N:N entre Pelicula y Actor incluyendo el rol/personaje
-- =============================================================================

CREATE TABLE PeliculaElenco (
    peli_id   INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    actor_id  INT NOT NULL REFERENCES Actor(actor_id) ON DELETE RESTRICT,               -- RN-13 (Protección catálogo)
    personaje VARCHAR(120) NOT NULL,
    PRIMARY KEY (peli_id, actor_id)
);
