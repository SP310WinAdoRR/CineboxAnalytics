-- =============================================================================
-- TABLA 15: UsuarioFavorita
-- REGLAS IMPLEMENTADAS: RN-06 (Posición 1 a 4 y unicidad de posición por usuario)
-- =============================================================================

CREATE TABLE UsuarioFavorita (
    usu_id   INT NOT NULL REFERENCES Usuario(usu_id) ON DELETE CASCADE,
    peli_id  INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    posicion INT NOT NULL CHECK (posicion BETWEEN 1 AND 4),                             -- RN-06
    PRIMARY KEY (usu_id, peli_id),
    CONSTRAINT unique_usuario_posicion UNIQUE (usu_id, posicion)                        -- RN-06
);
