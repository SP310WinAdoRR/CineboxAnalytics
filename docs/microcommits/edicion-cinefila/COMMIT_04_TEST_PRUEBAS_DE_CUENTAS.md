# Verifica cuentas, permisos y reglas de PostgreSQL

## Cambios

Añade una prueba de integración reproducible con HTTP y PostgreSQL.

## Motivo

Los recorridos normales se prueban junto con los rechazos de permisos y la integridad de los datos.

## Verificación

Ejecutar `python3 scripts/verificar_cuentas.py` con la base aislada y el puerto HTTP configurados. Resultado: OK para sesión, registro, permisos, reseñas, rollback, afiches, favoritas y objetos SQL del Avance 2.

## Archivos

- `scripts/verificar_cuentas.py`
