-- =============================================================================
-- TABLA 17: ListaPelicula
-- REGLAS IMPLEMENTADAS: RN-05 (No duplicidad de película en una misma lista y orden > 0)
-- =============================================================================

CREATE TABLE ListaPelicula (
    lista_id        INT NOT NULL REFERENCES Lista(lista_id) ON DELETE CASCADE,
    peli_id         INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    orden_en_lista  INT NOT NULL CHECK (orden_en_lista > 0),                            -- RN-05
    comentario_item TEXT,
    PRIMARY KEY (lista_id, peli_id)                                                     -- RN-05
);
