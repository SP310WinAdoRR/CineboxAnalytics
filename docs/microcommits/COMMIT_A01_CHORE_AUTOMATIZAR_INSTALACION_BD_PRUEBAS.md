# Microcommit A01

## Qué se hizo y por qué

Agrega el script `scripts/preparar_bd_pruebas.sh` para automatizar la creación limpia del esquema, datos semilla, procedimientos, triggers, vista e índices sobre una base de pruebas vacía, validando los conteos esperados (`17|1|2|25`).

## Archivos

- `scripts/preparar_bd_pruebas.sh`
- `docs/microcommits/COMMIT_A01_CHORE_AUTOMATIZAR_INSTALACION_BD_PRUEBAS.md`

## Verificación

```text
$ PGHOST=localhost PGPORT=55432 PGUSER=postgres PGDATABASE=cinebox_a01_test bash scripts/preparar_bd_pruebas.sh
Tablas | vistas del catálogo | índices adicionales | películas: 17|1|2|25
```
