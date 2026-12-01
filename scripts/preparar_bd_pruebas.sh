#!/usr/bin/env bash
set -euo pipefail
: "${PGDATABASE:?configura PGDATABASE con el nombre de una base de pruebas vacía}"
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
pg=(psql -X -d "$PGDATABASE" -v ON_ERROR_STOP=1)
if [[ $("${pg[@]}" -Atc "SELECT count(*) FROM pg_tables WHERE schemaname = 'public'") != 0 ]]; then
    printf '%s\n' "La base de pruebas ya tiene tablas. Usa una base vacía." >&2
    exit 1
fi
for file in 01_create 02_datos 03_procedimientos_triggers 04_vistas_indices; do
    "${pg[@]}" --single-transaction -f "$root/sql/$file.sql"
done
for file in 06_cuentas_y_afiches 07_afiches_locales; do
    "${pg[@]}" -f "$root/sql/$file.sql"
done
counts=$("${pg[@]}" -Atc "
    SELECT (SELECT count(*) FROM pg_tables WHERE schemaname='public'),
           (SELECT count(*) FROM pg_views WHERE schemaname='public' AND viewname='v_catalogo_peliculas'),
           (SELECT count(*) FROM pg_indexes WHERE schemaname='public'
            AND indexname IN ('idx_pelicula_titulo_prefijo', 'idx_review_pelicula_fecha')),
           (SELECT count(*) FROM pelicula)")
[[ "$counts" == '18|1|2|25' ]]
printf 'Tablas | vistas del catálogo | índices adicionales | películas: %s\n' "$counts"
