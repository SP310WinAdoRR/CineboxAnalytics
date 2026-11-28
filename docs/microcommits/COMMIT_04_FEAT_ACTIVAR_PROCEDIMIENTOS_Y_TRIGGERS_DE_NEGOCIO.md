# Microcommit 04

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-28T14:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Concentra la auditoría, las validaciones y las operaciones coordinadas en PostgreSQL.

## Archivos

- `sql/03_procedimientos_triggers.sql`
- `sql/03_programmability/procedures/01_pr_cambiar_plan_usuario.sql`
- `sql/03_programmability/procedures/02_pr_configurar_top4_favoritas.sql`
- `sql/03_programmability/procedures/03_pr_crear_lista_personalizada.sql`
- `sql/03_programmability/triggers/01_trg_auditar_cambio_suscripcion.sql`
- `sql/03_programmability/triggers/02_trg_validar_poster_patron.sql`
- `sql/03_programmability/triggers/03_trg_validar_fecha_publicacion.sql`
- `sql/03_programmability/triggers/04_trg_validar_limite_favoritas.sql`

## Verificación

```text
$ psql -X -v ON_ERROR_STOP=1 -f sql/03_procedimientos_triggers.sql
CREATE FUNCTION
CREATE TRIGGER
CREATE FUNCTION
CREATE TRIGGER
CREATE FUNCTION
CREATE TRIGGER
CREATE FUNCTION
CREATE TRIGGER
CREATE PROCEDURE
CREATE PROCEDURE
CREATE PROCEDURE

$ psql -XAt -v ON_ERROR_STOP=1 -c SELECT (SELECT count(*) FROM pg_proc WHERE pronamespace='public'::regnamespace AND prokind='p'), (SELECT count(*) FROM pg_trigger WHERE NOT tgisinternal)
3|4
```
