# Microcommit A08

## Qué se hizo y por qué

Documenta en `docs/consultas-catalogo.md` los planes de ejecución reales obtenidos con `EXPLAIN (ANALYZE, BUFFERS)` en PostgreSQL 18.6 para `v_catalogo_peliculas` y `review`, explicando por qué el optimizador elige recorrido secuencial sobre los datos semilla pequeños frente a los índices `idx_pelicula_titulo_prefijo` e `idx_review_pelicula_fecha`.

## Archivos

- `docs/consultas-catalogo.md`
- `docs/microcommits/COMMIT_A08_DOCS_EXPLICAR_CONSULTAS_E_INDICES.md`

## Verificación

```text
EXPLAIN (ANALYZE, BUFFERS) ejecutados en PostgreSQL 18.6:
- v_catalogo_peliculas (Incept%): Execution Time 1.015 ms (Seq Scan on pelicula, 1 row)
- review (peli_id = 1): Execution Time 0.163 ms (Seq Scan + Sort, 4 rows)
```
