-- =============================================================================
-- TRIGGER 03 (BEFORE INSERT OR UPDATE): Validar Fecha de Reseña (RN-09)
-- DESCRIPCIÓN: Ninguna reseña puede tener fecha anterior al registro del usuario
-- =============================================================================

CREATE OR REPLACE FUNCTION fn_validar_fecha_publicacion()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    v_fecha_registro DATE;
BEGIN
    SELECT usu_fechaRegistro INTO v_fecha_registro
    FROM Usuario
    WHERE usu_id = NEW.usu_id;

    -- La FK de Review se encarga de usuarios inexistentes (SQLSTATE 23503).
    IF NOT FOUND THEN
        RETURN NEW;
    END IF;

    IF NEW.review_fecha::DATE < v_fecha_registro THEN
        RAISE EXCEPTION 'Operación rechazada (RN-09): La fecha de reseña (%) es anterior al registro del usuario (%).',
            NEW.review_fecha::DATE, v_fecha_registro;
    END IF;

    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_validar_fecha_publicacion
BEFORE INSERT OR UPDATE ON Review
FOR EACH ROW EXECUTE FUNCTION fn_validar_fecha_publicacion();
