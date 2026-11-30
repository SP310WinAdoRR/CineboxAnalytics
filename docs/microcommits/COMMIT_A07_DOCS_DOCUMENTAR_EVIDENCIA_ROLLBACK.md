# Microcommit A07

## Qué se hizo y por qué

Documenta en `docs/evidencia-rollback.md` la estructura de comprobación del rollback transaccional desde la interfaz web junto con los conteos base verificados en PostgreSQL 18.6 (`22` cabeceras, `105` detalles, `0` filas fallidas).

## Archivos

- `docs/evidencia-rollback.md`
- `docs/microcommits/COMMIT_A07_DOCS_DOCUMENTAR_EVIDENCIA_ROLLBACK.md`

## Verificación

```text
$ psql -X -d cinebox_test -v ON_ERROR_STOP=1 -f sql/05_verificar_rollback.sql
cabeceras: 22 | detalles: 105 | filas 'Lista prueba rollback': 0
```
