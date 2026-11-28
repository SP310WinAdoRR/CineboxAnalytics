-- =============================================================================
-- TABLA 02: AuditoriaSuscripcion
-- REGLAS IMPLEMENTADAS: RNF-05 y RN-11 (Trazabilidad histórica de cambios de plan)
-- =============================================================================

CREATE TABLE AuditoriaSuscripcion (
    aud_id           SERIAL PRIMARY KEY,
    usu_id           INT NOT NULL REFERENCES Usuario(usu_id) ON DELETE CASCADE,
    aud_planAnterior VARCHAR(10) NOT NULL CHECK (aud_planAnterior IN ('GRATUITO', 'PATRON')),
    aud_planNuevo    VARCHAR(10) NOT NULL CHECK (aud_planNuevo IN ('GRATUITO', 'PATRON')),
    aud_fecha        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
