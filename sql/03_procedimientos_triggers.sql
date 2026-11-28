-- =============================================================================
-- ARCHIVO ORQUESTADOR DE LÓGICA: 03_procedimientos_triggers.sql
-- DESCRIPCIÓN: Registra los 4 triggers de reglas de negocio y los 3 procedimientos almacenados
-- =============================================================================

-- 1. Triggers (BEFORE y AFTER)
\ir 03_programmability/triggers/01_trg_auditar_cambio_suscripcion.sql
\ir 03_programmability/triggers/02_trg_validar_poster_patron.sql
\ir 03_programmability/triggers/03_trg_validar_fecha_publicacion.sql
\ir 03_programmability/triggers/04_trg_validar_limite_favoritas.sql

-- 2. Procedimientos Almacenados (Casos de Uso RF-04, RF-08 y RF-09)
\ir 03_programmability/procedures/01_pr_cambiar_plan_usuario.sql
\ir 03_programmability/procedures/02_pr_configurar_top4_favoritas.sql
\ir 03_programmability/procedures/03_pr_crear_lista_personalizada.sql
