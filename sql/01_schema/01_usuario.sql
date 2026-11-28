-- =============================================================================
-- TABLA 01: Usuario
-- REGLAS IMPLEMENTADAS: RN-01 (PK y Correo Único), RN-04 (CHECK Plan), RN-07 (DEFAULT Plan)
-- =============================================================================

CREATE TABLE Usuario (
    usu_id            SERIAL PRIMARY KEY,                                               -- RN-01
    usu_nombre        VARCHAR(100) NOT NULL,
    usu_correo        VARCHAR(150) NOT NULL UNIQUE,                                     -- RN-01
    usu_clave         VARCHAR(255) NOT NULL,
    usu_fnacimiento   DATE NOT NULL CHECK (usu_fnacimiento <= CURRENT_DATE - INTERVAL '13 years'),
    usu_genero        VARCHAR(20) NOT NULL CHECK (usu_genero IN ('Masculino', 'Femenino', 'No Binario', 'Otro')),
    usu_bio           TEXT,
    usu_esPago        VARCHAR(10) NOT NULL DEFAULT 'GRATUITO'                           -- RN-07
                      CHECK (usu_esPago IN ('GRATUITO', 'PATRON')),                     -- RN-04
    usu_fechaRegistro DATE NOT NULL DEFAULT CURRENT_DATE
);
