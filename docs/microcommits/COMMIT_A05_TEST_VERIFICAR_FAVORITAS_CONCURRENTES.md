# Microcommit A05

## Qué se hizo y por qué

Agrega el script `scripts/verificar_favoritas_concurrentes.py` para validar que dos peticiones simultáneas sobre un usuario con tres favoritas solo asignan la cuarta posición a una petición (HTTP `201`) y rechazan la restante por el trigger `RN-10` (HTTP `400`).

## Archivos

- `scripts/verificar_favoritas_concurrentes.py`
- `docs/microcommits/COMMIT_A05_TEST_VERIFICAR_FAVORITAS_CONCURRENTES.md`

## Verificación

```text
$ python -m py_compile scripts/verificar_favoritas_concurrentes.py
(salida 0; pendiente de ejecución en vivo con la API Spring Boot levantada)
```
