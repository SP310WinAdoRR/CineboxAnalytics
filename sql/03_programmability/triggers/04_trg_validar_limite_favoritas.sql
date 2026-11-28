-- =============================================================================
-- TRIGGER 04 (BEFORE INSERT): Validar Límite de 4 Películas Favoritas (RN-10)
-- DESCRIPCIÓN: Impide que un usuario acumule más de 4 películas en su Top de perfil
-- =============================================================================

CREATE OR REPLACE FUNCTION fn_validar_limite_favoritas()
RETURNS TRIGGER LANGUAGE plpgsql AS $$
DECLARE
    v_conteo INT;
BEGIN
    -- Coordina inserciones para el mismo usuario con el procedimiento del Top 4.
    PERFORM 1 FROM Usuario WHERE usu_id = NEW.usu_id FOR UPDATE;

    SELECT COUNT(*) INTO v_conteo
    FROM UsuarioFavorita
    WHERE usu_id = NEW.usu_id;

    IF v_conteo >= 4 THEN
        RAISE EXCEPTION 'Operación rechazada (RN-10): El usuario % ya alcanzó el límite máximo de 4 películas favoritas.',
            NEW.usu_id;
    END IF;

    RETURN NEW;
END;
$$;

CREATE OR REPLACE TRIGGER trg_validar_limite_favoritas
BEFORE INSERT ON UsuarioFavorita
FOR EACH ROW EXECUTE FUNCTION fn_validar_limite_favoritas();
