-- =============================================================================
-- TABLA 03: Pelicula
-- REGLAS IMPLEMENTADAS: RN-01 (PK Película), RN-03 (Duración estrictamente positiva)
-- =============================================================================

CREATE TABLE Pelicula (
    peli_id             SERIAL PRIMARY KEY,                                             -- RN-01
    peli_tituloOriginal VARCHAR(200) NOT NULL,
    peli_idiomaOriginal VARCHAR(50) NOT NULL,
    peli_pais           VARCHAR(60) NOT NULL,
    peli_duracion       INT NOT NULL CHECK (peli_duracion > 0),                         -- RN-03
    peli_bio            TEXT,
    peli_fechaEstreno   DATE NOT NULL
);
