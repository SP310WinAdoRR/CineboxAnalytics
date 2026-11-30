# Microcommit A09

## Qué se hizo y por qué

Valida en `docs/revision-modelo.md` las 17 tablas, 17 claves primarias, 21 llaves foráneas (38 restricciones en `information_schema.table_constraints`) y las reglas `ON DELETE` (`CASCADE`, `RESTRICT`, `SET NULL`) en PostgreSQL 18.6.

## Archivos

- `docs/revision-modelo.md`
- `docs/microcommits/COMMIT_A09_DOCS_VALIDAR_DIAGRAMA_RELACIONAL.md`

## Verificación

```text
Consultas sobre information_schema.table_constraints e information_schema.referential_constraints en PostgreSQL 18.6:
17 tablas, 38 restricciones PK/FK y 7 reglas de eliminación en review/listapelicula/peliculadirector verificadas.
```
