-- =============================================================================
-- PROCEDIMIENTO 03 (RF-09): Crear Lista Personalizada con Elementos (Maestro-Detalle)
-- DESCRIPCIÓN: Inserta el encabezado en Lista y sus ítems en ListaPelicula atómicamente
-- =============================================================================

CREATE OR REPLACE PROCEDURE pr_crear_lista_personalizada(
    p_usu_id        INT,
    p_titulo        VARCHAR,
    p_descripcion   TEXT,
    p_es_publica    BOOLEAN,
    p_peliculas_ids INT[]
)
LANGUAGE plpgsql AS $$
DECLARE
    v_lista_id INT;
    v_peli_id  INT;
    v_orden    INT := 1;
    v_plan     VARCHAR(10);
BEGIN
    -- Mantiene estable el plan del autor mientras se crea una lista privada.
    SELECT usu_esPago INTO v_plan FROM Usuario WHERE usu_id = p_usu_id FOR SHARE;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'No se puede crear la lista: El usuario % no existe.', p_usu_id;
    END IF;

    IF ARRAY_LENGTH(p_peliculas_ids, 1) IS NULL OR ARRAY_LENGTH(p_peliculas_ids, 1) = 0 THEN
        RAISE EXCEPTION 'Una lista debe contener al menos una película.';
    END IF;

    IF p_es_publica IS FALSE AND v_plan <> 'PATRON' THEN
        RAISE EXCEPTION 'Solo los usuarios con suscripción PATRON pueden crear listas privadas.';
    END IF;

    -- 1. Insertar registro Maestro
    INSERT INTO Lista (usu_id, lista_titulo, lista_descripcion, lista_esPublica)
    VALUES (p_usu_id, p_titulo, p_descripcion, p_es_publica)
    RETURNING lista_id INTO v_lista_id;

    -- 2. Insertar registros Detalle iterando el arreglo de IDs
    FOREACH v_peli_id IN ARRAY p_peliculas_ids LOOP
        IF NOT EXISTS (SELECT 1 FROM Pelicula WHERE peli_id = v_peli_id) THEN
            RAISE EXCEPTION 'La película con ID % no existe en el catálogo. Se revierte la creación de la lista.', v_peli_id;
        END IF;

        INSERT INTO ListaPelicula (lista_id, peli_id, orden_en_lista, comentario_item)
        VALUES (v_lista_id, v_peli_id, v_orden, NULL);

        v_orden := v_orden + 1;
    END LOOP;
END;
$$;
