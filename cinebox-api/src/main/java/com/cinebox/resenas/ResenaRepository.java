package com.cinebox.resenas;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ResenaRepository {
    private static final String COLUMNAS = """
            review_id, peli_id, usu_id, poster_id, review_fecha,
            review_score, review_esfavorita, review_comentario, review_esspoiler
            """;

    private static final RowMapper<Resena> MAPPER = (rs, row) -> new Resena(
            rs.getInt("review_id"),
            rs.getObject("peli_id", Integer.class),
            rs.getObject("usu_id", Integer.class),
            rs.getObject("poster_id", Integer.class),
            rs.getObject("review_fecha", LocalDateTime.class),
            rs.getObject("review_score", BigDecimal.class),
            rs.getObject("review_esfavorita", Boolean.class),
            rs.getObject("review_comentario", String.class),
            rs.getObject("review_esspoiler", Boolean.class)
    );

    private final JdbcTemplate jdbc;

    public ResenaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Resena> findAll() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM review ORDER BY review_id", MAPPER);
    }

    public List<Resena> findAll(int limit, int offset) {
        return jdbc.query(
                "SELECT " + COLUMNAS + " FROM review ORDER BY review_id LIMIT ? OFFSET ?",
                MAPPER, limit, offset);
    }

    public Optional<Resena> findById(int id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM review WHERE review_id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public Resena create(ResenaEntrada data) {
        return jdbc.queryForObject("""
                INSERT INTO review (peli_id, usu_id, poster_id, review_fecha,
                         review_score, review_esfavorita, review_comentario, review_esspoiler)
                VALUES (?, ?, ?, COALESCE(?, LOCALTIMESTAMP), ?, COALESCE(?, FALSE), ?, COALESCE(?, FALSE))
                RETURNING
                """ + COLUMNAS, MAPPER, data.peliId(), data.usuId(), data.posterId(), data.fecha(), data.score(), data.esFavorita(), data.comentario(), data.esSpoiler());
    }

    public Optional<Resena> update(int id, ResenaEntrada data) {
        return jdbc.query("""
                UPDATE review
                SET peli_id = ?,
                    usu_id = ?,
                    poster_id = ?,
                    review_fecha = COALESCE(?, review_fecha),
                    review_score = ?,
                    review_esfavorita = COALESCE(?, review_esfavorita),
                    review_comentario = ?,
                    review_esspoiler = COALESCE(?, review_esspoiler)
                WHERE review_id = ? AND usu_id = ?
                RETURNING
                """ + COLUMNAS, MAPPER, data.peliId(), data.usuId(), data.posterId(), data.fecha(), data.score(), data.esFavorita(), data.comentario(), data.esSpoiler(), id, data.usuId()).stream().findFirst();
    }

    public boolean delete(int id, int usuario) {
        return jdbc.update("DELETE FROM review WHERE review_id = ? AND usu_id = ?", id, usuario) > 0;
    }

    public List<Resena> findByUsuario(int usuario) {
        return jdbc.query("SELECT " + COLUMNAS + """
                FROM review WHERE usu_id = ? ORDER BY review_fecha DESC, review_id DESC
                """, MAPPER, usuario);
    }

    public List<Resena> findByPelicula(int peliculaId) {
        return jdbc.query("""
                SELECT
                """ + COLUMNAS + """
                FROM review WHERE peli_id = ?
                ORDER BY review_fecha DESC, review_id DESC
                """, MAPPER, peliculaId);
    }
}
