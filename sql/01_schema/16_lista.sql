-- =============================================================================
-- TABLA 16: Lista
-- DESCRIPCIÓN: Encabezado maestro de listas temáticas creadas por los usuarios
-- =============================================================================

CREATE TABLE Lista (
    lista_id            SERIAL PRIMARY KEY,
    usu_id              INT NOT NULL REFERENCES Usuario(usu_id) ON DELETE CASCADE,
    lista_titulo        VARCHAR(150) NOT NULL CHECK (btrim(lista_titulo) <> ''),
    lista_descripcion   TEXT,
    lista_fechaCreacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    lista_esPublica     BOOLEAN NOT NULL DEFAULT TRUE
);
