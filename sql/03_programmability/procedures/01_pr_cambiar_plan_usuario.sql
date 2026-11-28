-- =============================================================================
-- PROCEDIMIENTO 01 (RF-04): Cambiar Plan de Suscripción del Usuario
-- PROTECCIÓN CONCURRENCIA: Bloqueo pesimista SELECT ... FOR UPDATE
-- =============================================================================

CREATE OR REPLACE PROCEDURE pr_cambiar_plan_usuario(
    p_usu_id     INT,
    p_nuevo_plan VARCHAR
)
LANGUAGE plpgsql AS $$
DECLARE
    v_plan_actual VARCHAR(10);
BEGIN
    IF p_nuevo_plan IS NULL OR p_nuevo_plan NOT IN ('GRATUITO', 'PATRON') THEN
        RAISE EXCEPTION 'El plan % no es válido. Debe ser GRATUITO o PATRON.', p_nuevo_plan;
    END IF;

    -- Bloqueo exclusivo de fila para prevenir Lost Update en solicitudes concurrentes
    SELECT usu_esPago INTO v_plan_actual
    FROM Usuario
    WHERE usu_id = p_usu_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'El usuario con ID % no existe en la plataforma.', p_usu_id;
    END IF;

    IF v_plan_actual = p_nuevo_plan THEN
        RAISE EXCEPTION 'El usuario % ya posee la suscripción %.', p_usu_id, p_nuevo_plan;
    END IF;

    UPDATE Usuario
    SET usu_esPago = p_nuevo_plan
    WHERE usu_id = p_usu_id;
    -- El trigger trg_auditar_cambio_suscripcion registra automáticamente el movimiento en AuditoriaSuscripcion
END;
$$;
