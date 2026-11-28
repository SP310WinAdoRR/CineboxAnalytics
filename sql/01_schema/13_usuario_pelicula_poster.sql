-- =============================================================================
-- TABLA 13: UsuarioPeliculaPoster
-- DESCRIPCIÓN: Selección de afiche personalizado de un usuario PATRON para una película (RN-08)
-- =============================================================================

CREATE TABLE UsuarioPeliculaPoster (
    usu_id    INT NOT NULL REFERENCES Usuario(usu_id) ON DELETE CASCADE,
    peli_id   INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    poster_id INT NOT NULL REFERENCES PeliculaPoster(poster_id) ON DELETE CASCADE,
    PRIMARY KEY (usu_id, peli_id)
);
