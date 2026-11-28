-- =============================================================================
-- TABLA 06: Actor
-- DESCRIPCIÓN: Actores y actrices del reparto cinematográfico
-- =============================================================================

CREATE TABLE Actor (
    actor_id           SERIAL PRIMARY KEY,
    actor_nombre       VARCHAR(120) NOT NULL,
    actor_fnacimiento  DATE,
    actor_nacionalidad VARCHAR(60) NOT NULL,
    actor_bio          TEXT
);
