package com.cinebox.peliculas;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class PeliculaRepository {
    private static final String COLUMNAS_PELICULA = """
            peli_id, peli_titulooriginal, peli_idiomaoriginal, peli_pais, peli_duracion, peli_bio, peli_fechaestreno
            """;

    private static final String COLUMNAS_CATALOGO = """
            peli_id, peli_titulooriginal, peli_idiomaoriginal, peli_pais, peli_duracion,
            peli_fechaestreno, directores, productoras, promedio_calificacion, total_reviews
            """;

    private static final RowMapper<Pelicula> MAPPER = (rs, row) -> new Pelicula(
            rs.getInt("peli_id"),
            rs.getObject("peli_titulooriginal", String.class),
            rs.getObject("peli_idiomaoriginal", String.class),
            rs.getObject("peli_pais", String.class),
            rs.getObject("peli_duracion", Integer.class),
            rs.getObject("peli_bio", String.class),
            rs.getObject("peli_fechaestreno", LocalDate.class)
    );

    private final JdbcTemplate jdbc;

    public PeliculaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Pelicula> findAll() {
        return jdbc.query("SELECT " + COLUMNAS_PELICULA + " FROM pelicula ORDER BY peli_id", MAPPER);
    }

    public List<Pelicula> findAll(int limit, int offset) {
        return jdbc.query(
                "SELECT " + COLUMNAS_PELICULA + " FROM pelicula ORDER BY peli_id LIMIT ? OFFSET ?",
                MAPPER, limit, offset);
    }

    public Optional<Pelicula> findById(int id) {
        return jdbc.query("SELECT " + COLUMNAS_PELICULA + " FROM pelicula WHERE peli_id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public Pelicula create(PeliculaEntrada data) {
        return jdbc.queryForObject("""
                INSERT INTO pelicula (peli_titulooriginal, peli_idiomaoriginal, peli_pais, peli_duracion,
                         peli_bio, peli_fechaestreno)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING
                """ + COLUMNAS_PELICULA, MAPPER, data.peliTitulo(), data.peliIdioma(), data.peliPais(), data.peliDuracion(), data.peliBio(), data.peliFechaEstreno());
    }

    public Optional<Pelicula> update(int id, PeliculaEntrada data) {
        return jdbc.query("""
                UPDATE pelicula
                SET peli_titulooriginal = ?,
                    peli_idiomaoriginal = ?,
                    peli_pais = ?,
                    peli_duracion = ?,
                    peli_bio = ?,
                    peli_fechaestreno = ?
                WHERE peli_id = ?
                RETURNING
                """ + COLUMNAS_PELICULA, MAPPER, data.peliTitulo(), data.peliIdioma(), data.peliPais(), data.peliDuracion(), data.peliBio(), data.peliFechaEstreno(), id).stream().findFirst();
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM pelicula WHERE peli_id = ?", id) > 0;
    }

    public List<PeliculaCatalogo> catalogo(String prefijo) {
        String filtro = prefijo.strip();
        if (filtro.isEmpty()) {
            return jdbc.query("""
                    SELECT
                    """ + COLUMNAS_CATALOGO + """
                    FROM v_catalogo_peliculas ORDER BY peli_titulooriginal, peli_id
                    """, CATALOGO);
        }
        String patron = filtro.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        return jdbc.query("""
                SELECT
                """ + COLUMNAS_CATALOGO + """
                FROM v_catalogo_peliculas
                WHERE lower(peli_titulooriginal) LIKE lower(?) ESCAPE '!'
                ORDER BY peli_titulooriginal, peli_id
                """, CATALOGO, patron);
    }

    private static final RowMapper<PeliculaCatalogo> CATALOGO = (rs, row) -> new PeliculaCatalogo(
            rs.getInt("peli_id"), rs.getString("peli_titulooriginal"),
            rs.getString("peli_idiomaoriginal"), rs.getString("peli_pais"),
            rs.getObject("peli_duracion", Integer.class), rs.getObject("peli_fechaestreno", LocalDate.class),
            rs.getString("directores"), rs.getString("productoras"),
            rs.getBigDecimal("promedio_calificacion"), rs.getLong("total_reviews")
    );

    public List<PeliculaCatalogo> mejorCalificadas() {
        return jdbc.query("""
                -- La subconsulta escalar obtiene el promedio global, ponderado por reseña.
                -- El endpoint compara cada promedio sin redondear con ese umbral.
                SELECT
                """ + COLUMNAS_CATALOGO + """
                FROM v_catalogo_peliculas
                WHERE promedio_calificacion > (SELECT AVG(review_score) FROM review)
                ORDER BY promedio_calificacion DESC, total_reviews DESC, peli_id
                """, CATALOGO);
    }
}
