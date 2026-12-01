package com.cinebox.listas;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class ListaRepository {
    private static final RowMapper<Lista> MAPPER = (rs, row) -> new Lista(
            rs.getInt("lista_id"), rs.getInt("usu_id"), rs.getString("lista_titulo"),
            rs.getString("lista_descripcion"), rs.getBoolean("lista_espublica"),
            rs.getObject("lista_fechacreacion", LocalDateTime.class).toLocalDate()
    );

    private final JdbcTemplate jdbc;

    public ListaRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Lista> findPublicas() {
        return jdbc.query("SELECT * FROM lista WHERE lista_espublica ORDER BY lista_id", MAPPER);
    }

    public List<Lista> findByUsuario(int usuId) {
        return jdbc.query("SELECT * FROM lista WHERE usu_id = ? ORDER BY lista_id", MAPPER, usuId);
    }

    public Optional<Lista> findById(int id) {
        return jdbc.query("SELECT * FROM lista WHERE lista_id = ?", MAPPER, id).stream().findFirst();
    }

    public List<PeliculaEnLista> findPeliculasDeLista(int id) {
        return jdbc.query("""
                SELECT lp.lista_id, p.peli_id, p.peli_titulooriginal, p.peli_idiomaoriginal,
                       p.peli_duracion, lp.orden_en_lista
                FROM listapelicula lp
                JOIN pelicula p ON p.peli_id = lp.peli_id
                WHERE lp.lista_id = ?
                ORDER BY lp.orden_en_lista, p.peli_id
                """, (rs, row) -> new PeliculaEnLista(rs.getInt("lista_id"), rs.getInt("peli_id"),
                rs.getString("peli_titulooriginal"), rs.getString("peli_idiomaoriginal"),
                rs.getInt("peli_duracion"), rs.getInt("orden_en_lista")), id);
    }

    public Optional<String> bloquearYLeerPlan(int usuId) {
        return jdbc.queryForList("SELECT usu_espago FROM usuario WHERE usu_id = ? FOR SHARE", String.class, usuId)
                .stream().findFirst();
    }

    public int insertarCabecera(CrearListaRequest data, boolean publica) {
        return jdbc.queryForObject("""
                INSERT INTO lista (usu_id, lista_titulo, lista_descripcion, lista_espublica)
                VALUES (?, ?, ?, ?)
                RETURNING lista_id
                """, Integer.class, data.usuId(), data.titulo(), data.descripcion(), publica);
    }

    public void agregarPelicula(int listaId, int peliId, int orden) {
        jdbc.update("""
                INSERT INTO listapelicula (lista_id, peli_id, orden_en_lista)
                VALUES (?, ?, ?)
                """, listaId, peliId, orden);
    }

    public Optional<Lista> update(int id, ListaEdicion data, boolean publica) {
        return jdbc.query("""
                UPDATE lista SET lista_titulo = ?, lista_descripcion = ?, lista_espublica = ?
                WHERE lista_id = ?
                RETURNING *
                """, MAPPER, data.titulo(), data.descripcion(), publica, id).stream().findFirst();
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM lista WHERE lista_id = ?", id) > 0;
    }
}
