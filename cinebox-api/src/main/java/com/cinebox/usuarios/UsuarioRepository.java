package com.cinebox.usuarios;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepository {
    private static final String COLUMNAS = """
            usu_id, usu_nombre, usu_correo, usu_fnacimiento, usu_genero, usu_bio, usu_espago, usu_fecharegistro
            """;

    private static final RowMapper<Usuario> MAPPER = (rs, row) -> new Usuario(
            rs.getInt("usu_id"), rs.getString("usu_nombre"), rs.getString("usu_correo"),
            rs.getObject("usu_fnacimiento", LocalDate.class), rs.getString("usu_genero"),
            rs.getString("usu_bio"), rs.getString("usu_espago"),
            rs.getObject("usu_fecharegistro", LocalDate.class)
    );

    private final JdbcTemplate jdbc;

    public UsuarioRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Usuario> findAll() {
        return jdbc.query("SELECT " + COLUMNAS + " FROM usuario ORDER BY usu_id", MAPPER);
    }

    public Optional<Usuario> findById(int id) {
        return jdbc.query("SELECT " + COLUMNAS + " FROM usuario WHERE usu_id = ?", MAPPER, id)
                .stream().findFirst();
    }

    public Usuario create(UsuarioEntrada data, String hash) {
        Usuario usuario = jdbc.queryForObject("""
                INSERT INTO usuario (usu_nombre, usu_correo, usu_fnacimiento, usu_genero, usu_bio)
                VALUES (?, ?, ?, ?, ?) RETURNING
                """ + COLUMNAS, MAPPER, data.nombre(), data.correo(), data.fechaNacimiento(),
                data.genero(), data.bio());
        guardarCredencial(usuario.usuId(), hash);
        return usuario;
    }

    public Optional<Usuario> update(int id, UsuarioEntrada data, String hash) {
        Optional<Usuario> resultado = jdbc.query("""
                UPDATE usuario
                SET usu_nombre = ?, usu_correo = ?,
                    usu_fnacimiento = ?, usu_genero = ?, usu_bio = ?
                WHERE usu_id = ?
                RETURNING
                """ + COLUMNAS, MAPPER, data.nombre(), data.correo(), data.fechaNacimiento(),
                data.genero(), data.bio(), id).stream().findFirst();
        if (hash != null && resultado.isPresent()) {
            guardarCredencial(id, hash);
        }
        return resultado;
    }

    private void guardarCredencial(int id, String hash) {
        jdbc.update("""
                INSERT INTO usuariocredencial (usu_id, clave_hash) VALUES (?, ?)
                ON CONFLICT (usu_id) DO UPDATE SET clave_hash = EXCLUDED.clave_hash
                """, id, hash);
    }

    public boolean delete(int id) {
        return jdbc.update("DELETE FROM usuario WHERE usu_id = ?", id) > 0;
    }

    public void cambiarPlan(int id, String plan) {
        jdbc.update("CALL pr_cambiar_plan_usuario(?, ?)", id, plan);
    }

    public void configurarTop4(int id, List<Integer> peliculas) {
        jdbc.update("CALL pr_configurar_top4_favoritas(?, ?, ?, ?, ?)", id,
                peliculas.get(0), peliculas.get(1), peliculas.get(2), peliculas.get(3));
    }

    public List<Favorita> favoritas(int id) {
        return jdbc.query("""
                SELECT f.peli_id, p.peli_titulooriginal, f.posicion
                FROM usuariofavorita f
                JOIN pelicula p ON p.peli_id = f.peli_id
                WHERE f.usu_id = ?
                ORDER BY f.posicion
                """, (rs, row) -> new Favorita(rs.getInt("peli_id"), rs.getString("peli_titulooriginal"),
                rs.getInt("posicion")), id);
    }

    public boolean bloquear(int id) {
        return !jdbc.queryForList("SELECT usu_id FROM usuario WHERE usu_id = ? FOR UPDATE", Integer.class, id)
                .isEmpty();
    }

    public void borrarFavoritas(int usuario) {
        jdbc.update("DELETE FROM usuariofavorita WHERE usu_id = ?", usuario);
    }

    public int insertarFavorita(int id, Integer peliId) {
        // Elegimos la primera posición libre. Con cuatro ocupadas, el trigger rechaza el intento.
        return jdbc.queryForObject("""
                INSERT INTO usuariofavorita (usu_id, peli_id, posicion)
                VALUES (?, ?, COALESCE((
                    SELECT min(pos) FROM generate_series(1, 4) AS posiciones(pos)
                    WHERE pos NOT IN (SELECT posicion FROM usuariofavorita WHERE usu_id = ?)
                ), 4))
                RETURNING posicion
                """, Integer.class, id, peliId, id);
    }

    public void quitarFavorita(int usuario, int pelicula) {
        jdbc.update("DELETE FROM usuariofavorita WHERE usu_id = ? AND peli_id = ?", usuario, pelicula);
    }

    public List<CambioPlan> auditoria(int id) {
        return jdbc.query("""
                SELECT aud_id, aud_plananterior, aud_plannuevo, aud_fecha
                FROM auditoriasuscripcion
                WHERE usu_id = ?
                ORDER BY aud_id DESC
                """, (rs, row) -> new CambioPlan(rs.getInt("aud_id"), rs.getString("aud_plananterior"),
                rs.getString("aud_plannuevo"), rs.getObject("aud_fecha", LocalDateTime.class)), id);
    }
}
