-- =============================================================================
-- TABLA 05: Director
-- DESCRIPCIÓN: Directores y realizadores cinematográficos
-- =============================================================================

CREATE TABLE Director (
    dir_id          SERIAL PRIMARY KEY,
    dir_nombre      VARCHAR(120) NOT NULL,
    dir_pais        VARCHAR(60) NOT NULL,
    dir_fnacimiento DATE,
    dir_bio         TEXT
);
