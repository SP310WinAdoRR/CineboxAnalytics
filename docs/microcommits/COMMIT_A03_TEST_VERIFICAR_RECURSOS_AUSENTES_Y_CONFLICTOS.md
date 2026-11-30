# Microcommit A03

## Qué se hizo y por qué

Agrega el script `scripts/verificar_conflictos_actualizacion.py` para verificar con usuarios temporales que la actualización con correo duplicado devuelve HTTP `409` conservando el registro original y que editar un usuario eliminado responde HTTP `404`.

## Archivos

- `scripts/verificar_conflictos_actualizacion.py`
- `docs/microcommits/COMMIT_A03_TEST_VERIFICAR_RECURSOS_AUSENTES_Y_CONFLICTOS.md`

## Verificación

```text
$ python -m py_compile scripts/verificar_conflictos_actualizacion.py
(salida 0; pendiente de ejecución en vivo con la API Spring Boot levantada)
```
