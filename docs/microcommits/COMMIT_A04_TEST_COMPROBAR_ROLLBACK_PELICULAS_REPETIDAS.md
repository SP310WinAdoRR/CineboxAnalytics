# Microcommit A04

## Qué se hizo y por qué

Agrega el script `scripts/verificar_rollback_duplicado.py` para confirmar que `POST /listas/completa` con películas repetidas falla por la clave primaria compuesta `listapelicula_pkey` (HTTP `409`) y revierte completamente la cabecera y los detalles en PostgreSQL.

## Archivos

- `scripts/verificar_rollback_duplicado.py`
- `docs/microcommits/COMMIT_A04_TEST_COMPROBAR_ROLLBACK_PELICULAS_REPETIDAS.md`

## Verificación

```text
$ python -m py_compile scripts/verificar_rollback_duplicado.py
(salida 0; pendiente de ejecución en vivo con la API Spring Boot y PostgreSQL levantados)
```
