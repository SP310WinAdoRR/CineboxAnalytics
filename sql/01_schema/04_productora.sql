-- =============================================================================
-- TABLA 04: Productora
-- DESCRIPCIÓN: Estudios y casas productoras cinematográficas
-- =============================================================================

CREATE TABLE Productora (
    prod_id     SERIAL PRIMARY KEY,
    prod_nombre VARCHAR(120) NOT NULL UNIQUE,
    prod_pais   VARCHAR(60) NOT NULL
);
