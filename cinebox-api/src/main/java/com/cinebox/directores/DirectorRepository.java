package com.cinebox.directores;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class DirectorRepository {
    private static final RowMapper<Director> MAPPER = (rs, row) -> new Director(
            rs.getInt("dir_id"),
            rs.getObject("dir_nombre", String.class),
            rs.getObject("dir_pais", String.class),
            rs.getObject("dir_fnacimiento", LocalDate.class),
            rs.getObject("dir_bio", String.class)
    );

    private final JdbcTemplate jdbc;

    public DirectorRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Director> findAll() {
        return jdbc.query("SELECT * FROM director ORDER BY dir_id", MAPPER);
    }

    public Optional<Director> findById(int id) {
        return jdbc.query("SELECT * FROM director WHERE dir_id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public Director create(DirectorEntrada data) {
        return jdbc.queryForObject("""
                INSERT INTO director (dir_nombre, dir_pais, dir_fnacimiento, dir_bio)
                VALUES (?, ?, ?, ?)
                RETURNING *
                """, MAPPER, data.nombre(), data.pais(), data.fechaNacimiento(), data.bio());
    }

    public Optional<Director> update(int id, DirectorEntrada data) {
        return jdbc.query("""
                UPDATE director
                SET dir_nombre = ?,
                    dir_pais = ?,
                    dir_fnacimiento = ?,
                    dir_bio = ?
                WHERE dir_id = ?
                RETURNING *
                """, MAPPER, data.nombre(), data.pais(), data.fechaNacimiento(), data.bio(), id).stream().findFirst();
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM director WHERE dir_id = ?", id) > 0;
    }

}
