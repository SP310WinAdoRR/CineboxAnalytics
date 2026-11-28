-- Vista del catálogo consultada desde GET /peliculas/catalogo y /peliculas/mejor-calificadas.
-- Cada relación se agrega por separado para que los JOIN no multipliquen el conteo de reseñas.
CREATE OR REPLACE VIEW v_catalogo_peliculas AS
SELECT p.peli_id, p.peli_tituloOriginal, p.peli_idiomaOriginal, p.peli_pais,
       p.peli_duracion, p.peli_fechaEstreno,
       COALESCE(d.directores, '') AS directores,
       COALESCE(pr.productoras, '') AS productoras,
       r.promedio_calificacion,
       COALESCE(r.total_reviews, 0) AS total_reviews
FROM Pelicula p
LEFT JOIN (
    -- Una fila por película con los nombres de sus directores.
    SELECT pd.peli_id, string_agg(d.dir_nombre, ', ' ORDER BY d.dir_nombre) AS directores
    FROM PeliculaDirector pd
    JOIN Director d ON d.dir_id = pd.dir_id
    GROUP BY pd.peli_id
) d ON d.peli_id = p.peli_id
LEFT JOIN (
    -- Una fila por película con los nombres de sus productoras.
    SELECT pp.peli_id, string_agg(pr.prod_nombre, ', ' ORDER BY pr.prod_nombre) AS productoras
    FROM PeliculaProductora pp
    JOIN Productora pr ON pr.prod_id = pp.prod_id
    GROUP BY pp.peli_id
) pr ON pr.peli_id = p.peli_id
LEFT JOIN (
    -- Promedio sin redondear y cantidad real de reseñas de cada película.
    SELECT peli_id, avg(review_score) AS promedio_calificacion, count(*) AS total_reviews
    FROM Review
    GROUP BY peli_id
) r ON r.peli_id = p.peli_id;

-- Apoya la búsqueda por prefijo de título con lower(titulo) LIKE lower('prefijo%').
CREATE INDEX IF NOT EXISTS idx_pelicula_titulo_prefijo
    ON Pelicula (lower(peli_tituloOriginal) text_pattern_ops);

-- Apoya el filtro de reseñas por película y su orden cronológico con desempate por ID.
CREATE INDEX IF NOT EXISTS idx_review_pelicula_fecha
    ON Review (peli_id, review_fecha DESC, review_id DESC);
