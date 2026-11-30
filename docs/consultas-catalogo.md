# Consultas e índices del catálogo

La vista `v_catalogo_peliculas` resume por separado directores, productoras y reseñas. El conteo se calcula antes de combinar las relaciones para evitar que varios directores o productoras multipliquen las reseñas de una película. El ranking compara el promedio de cada película con el promedio de todas las críticas.

Consultas ejecutadas en PostgreSQL 18.6 sobre los datos semilla (`25` películas, `110` reseñas):

```sql
ANALYZE pelicula;
ANALYZE review;
EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM v_catalogo_peliculas
WHERE lower(peli_titulooriginal) LIKE lower('Incept%');

EXPLAIN (ANALYZE, BUFFERS)
SELECT * FROM review WHERE peli_id = 1 ORDER BY review_fecha DESC, review_id DESC;
```

- `idx_pelicula_titulo_prefijo` corresponde a la búsqueda por el inicio del título, sin distinguir mayúsculas (`lower(peli_titulooriginal) text_pattern_ops`).
- `idx_review_pelicula_fecha` corresponde al filtro por película y al orden cronológico de las reseñas (`(peli_id, review_fecha DESC, review_id DESC)`).
- PostgreSQL puede elegir un recorrido secuencial con pocas filas.

## Resultados observados (PostgreSQL 18.6)

1. **Consulta sobre `v_catalogo_peliculas` (`Incept%`)**:
   - Planificación: `4.711 ms`; Ejecución: `1.015 ms` (`1` fila devuelta).
   - Sobre `pelicula`, el optimizador eligió `Seq Scan on pelicula p` (`cost=0.00..1.38`, `actual time=0.037..0.045`, `Rows Removed by Filter: 24`, `Buffers: shared hit=1`) en lugar de `idx_pelicula_titulo_prefijo`, ya que la tabla semilla tiene solo `25` filas (una página de disco) y el recorrido secuencial es más económico que acceder al índice.
   - El resto del plan realiza `HashAggregate` sobre `review` (`110` filas agrupadas en `25`) y `Merge Left Join` con las subconsultas agregadas de `peliculadirector` y `peliculaproductora`.

2. **Consulta sobre `review` (`peli_id = 1`)**:
   - Planificación: `1.521 ms`; Ejecución: `0.163 ms` (`4` filas devueltas).
   - El optimizador eligió `Seq Scan on review` (`cost=0.00..3.38`, `actual time=0.037..0.050`, `Rows Removed by Filter: 106`, `Buffers: shared hit=2`) seguido de `Sort` (`quicksort Memory: 25kB`) en lugar de `idx_review_pelicula_fecha`, debido al tamaño reducido de la tabla semilla (`110` filas). Con un volumen mayor de reseñas, el índice compuesto evita tanto el escaneo completo como el ordenamiento en memoria.
