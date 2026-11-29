# Microcommit 11

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-29T17:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Automatiza las pruebas de integración e incluye consultas de verificación para la sustentación.

## Archivos

- `scripts/verificar_sistema.py`
- `sql/05_verificar_rollback.sql`

## Verificación

```text
$ python3 scripts/verificar_sistema.py
Rollback comprobado. Cabeceras|detalles antes y después: 24|109.
Esquema, catálogo, ranking, índices, cinco CRUD, procedimientos, triggers y concurrencia verificados.
```
