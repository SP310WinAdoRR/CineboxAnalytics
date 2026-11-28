-- =============================================================================
-- TRIGGER 01 (AFTER UPDATE): Auditoría de Cambios de Suscripción (RN-11, RNF-05)
-- TABLA ORIGEN: Usuario -> TABLA DESTINO: AuditoriaSuscripcion
-- =============================================================================

CREATE OR REPLACE FUNCTION fn_auditar_cambio_suscripcion()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
BEGIN
    INSERT INTO AuditoriaSuscripcion (usu_id, aud_planAnterior, aud_planNuevo, aud_fecha)
    VALUES (NEW.usu_id, OLD.usu_esPago, NEW.usu_esPago, CURRENT_TIMESTAMP);
    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_auditar_cambio_suscripcion
AFTER UPDATE OF usu_esPago ON Usuario
FOR EACH ROW
WHEN (OLD.usu_esPago IS DISTINCT FROM NEW.usu_esPago)
EXECUTE FUNCTION fn_auditar_cambio_suscripcion();
