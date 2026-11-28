-- =============================================================================
-- TABLA 08: PeliculaPremio
-- DESCRIPCIÓN: Galardones y nominaciones otorgados a películas en festivales
-- =============================================================================

CREATE TABLE PeliculaPremio (
    premio_id     SERIAL PRIMARY KEY,
    peli_id       INT NOT NULL REFERENCES Pelicula(peli_id) ON DELETE CASCADE,
    premio_nombre VARCHAR(150) NOT NULL,
    festival      VARCHAR(150) NOT NULL,
    premio_anio   INT NOT NULL CHECK (premio_anio >= 1895)                              -- RN-12 (Año válido cine)
);
