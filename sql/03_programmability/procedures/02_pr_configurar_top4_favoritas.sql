-- =============================================================================
-- PROCEDIMIENTO 02 (RF-08): Configurar las 4 Películas Favoritas del Perfil
-- DESCRIPCIÓN: Reemplaza atómicamente el Top 4 validando unicidad y existencia
-- =============================================================================

CREATE OR REPLACE PROCEDURE pr_configurar_top4_favoritas(
    p_usu_id INT,
    p_peli_1 INT,
    p_peli_2 INT,
    p_peli_3 INT,
    p_peli_4 INT
)
LANGUAGE plpgsql AS $$
DECLARE
    v_peli_id INT;
    v_arr_pelis INT[] := ARRAY[p_peli_1, p_peli_2, p_peli_3, p_peli_4];
BEGIN
    -- Validar y bloquear fila del usuario para serializar cambios de su perfil
    PERFORM 1 FROM Usuario WHERE usu_id = p_usu_id FOR UPDATE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'El usuario con ID % no existe.', p_usu_id;
    END IF;

    -- Validar que las 4 películas sean distintas entre sí
    IF p_peli_1 IN (p_peli_2, p_peli_3, p_peli_4) OR
       p_peli_2 IN (p_peli_3, p_peli_4) OR
       p_peli_3 = p_peli_4 THEN
        RAISE EXCEPTION 'Las 4 películas seleccionadas para el Top 4 deben ser totalmente diferentes.';
    END IF;

    -- Verificar existencia de cada película en el catálogo
    FOREACH v_peli_id IN ARRAY v_arr_pelis LOOP
        IF NOT EXISTS (SELECT 1 FROM Pelicula WHERE peli_id = v_peli_id) THEN
            RAISE EXCEPTION 'La película con ID % no existe en el catálogo.', v_peli_id;
        END IF;
    END LOOP;

    -- Reemplazar selección anterior dentro de la misma unidad transaccional
    DELETE FROM UsuarioFavorita WHERE usu_id = p_usu_id;

    INSERT INTO UsuarioFavorita (usu_id, peli_id, posicion) VALUES
        (p_usu_id, p_peli_1, 1),
        (p_usu_id, p_peli_2, 2),
        (p_usu_id, p_peli_3, 3),
        (p_usu_id, p_peli_4, 4);
END;
$$;
