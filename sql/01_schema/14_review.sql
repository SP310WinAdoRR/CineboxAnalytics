-- =============================================================================
-- TABLA 14: Review
-- REGLAS IMPLEMENTADAS: RN-02 (Rango de calificación 0.5 a 5.0), RNF-01 (Integridad FK)
-- =============================================================================

CREATE TABLE Review (
    review_id         SERIAL PRIMARY KEY,
    peli_id           INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,      -- RNF-01
    usu_id            INT NOT NULL REFERENCES Usuario(usu_id) ON DELETE CASCADE,        -- RNF-01
    poster_id         INT REFERENCES PeliculaPoster(poster_id) ON DELETE SET NULL,
    review_fecha      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    review_score      NUMERIC(2,1) NOT NULL CHECK (review_score BETWEEN 0.5 AND 5.0),   -- RN-02
    review_esFavorita BOOLEAN NOT NULL DEFAULT FALSE,
    review_comentario TEXT,
    review_esSpoiler  BOOLEAN NOT NULL DEFAULT FALSE
);
