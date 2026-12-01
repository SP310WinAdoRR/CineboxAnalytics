-- =============================================================================
-- TRIGGER 02 (BEFORE INSERT OR UPDATE): Validar Póster Personalizado (RN-08)
-- DESCRIPCIÓN: Solo usuarios con plan 'PATRON' pueden personalizar afiches
-- =============================================================================

CREATE OR REPLACE FUNCTION fn_validar_poster_patron()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    v_es_pago VARCHAR(10);
BEGIN
    SELECT usu_esPago INTO v_es_pago
    FROM Usuario
    WHERE usu_id = NEW.usu_id
    FOR SHARE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El usuario con ID % no existe.', NEW.usu_id;
    END IF;

    IF v_es_pago <> 'PATRON' THEN
        RAISE EXCEPTION 'Operación rechazada (RN-08): El usuario % posee cuenta % y no puede personalizar afiches.',
            NEW.usu_id, v_es_pago;
    END IF;

    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_validar_poster_patron
BEFORE INSERT OR UPDATE ON UsuarioPeliculaPoster
FOR EACH ROW EXECUTE FUNCTION fn_validar_poster_patron();
