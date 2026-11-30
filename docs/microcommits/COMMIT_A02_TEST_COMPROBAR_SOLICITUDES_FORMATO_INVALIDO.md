# Microcommit A02

## Qué se hizo y por qué

Agrega el script `scripts/verificar_http_invalido.py` para comprobar que las solicitudes con JSON mal formado, tipos de dato inválidos, cuerpo ausente o parámetros de ruta no numéricos responden HTTP `400` con `{"error": "..."}` desde `ManejadorErrores`.

## Archivos

- `scripts/verificar_http_invalido.py`
- `docs/microcommits/COMMIT_A02_TEST_COMPROBAR_SOLICITUDES_FORMATO_INVALIDO.md`

## Verificación

```text
$ python -m py_compile scripts/verificar_http_invalido.py
(salida 0; pendiente de ejecución en vivo con la API Spring Boot levantada)
```
