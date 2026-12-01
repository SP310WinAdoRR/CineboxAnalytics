package com.cinebox.afiches;

import com.cinebox.comun.Api;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AficheService {
    public record Afiche(int id, int peliId, String url, boolean predeterminado, boolean elegido) {}
    private final JdbcTemplate jdbc;

    public AficheService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Afiche> visibles(Integer usuario, boolean patron, Integer pelicula) {
        return jdbc.query("""
                SELECT a.poster_id, a.peli_id, a.poster_url, a.poster_espredeterminado,
                       COALESCE(a.poster_id = eleccion.poster_id, false) elegido
                FROM peliculaposter a
                LEFT JOIN usuariopeliculaposter eleccion
                    ON eleccion.peli_id = a.peli_id AND eleccion.usu_id = ? AND ?
                WHERE a.poster_url LIKE '/afiches/%' AND (? OR a.poster_espredeterminado)
                  AND (CAST(? AS integer) IS NULL OR a.peli_id = ?)
                ORDER BY a.peli_id, a.poster_espredeterminado DESC, a.poster_id
                """, (rs, row) -> new Afiche(rs.getInt(1), rs.getInt(2), rs.getString(3),
                rs.getBoolean(4), rs.getBoolean(5)), usuario, patron, patron, pelicula, pelicula);
    }

    @Transactional
    public void elegir(int usuario, int pelicula, int afiche) {
        exigirPatron(usuario);
        int escritos = jdbc.update("""
                INSERT INTO usuariopeliculaposter (usu_id, peli_id, poster_id)
                SELECT ?, peli_id, poster_id FROM peliculaposter
                WHERE peli_id = ? AND poster_id = ? AND poster_url LIKE '/afiches/%'
                ON CONFLICT (usu_id, peli_id) DO UPDATE SET poster_id = EXCLUDED.poster_id
                """, usuario, pelicula, afiche);
        if (escritos == 0) {
            throw new Api.NoEncontrado("El afiche no está disponible para esta película.");
        }
    }

    @Transactional
    public void restablecer(int usuario, int pelicula) {
        exigirPatron(usuario);
        jdbc.update("DELETE FROM usuariopeliculaposter WHERE usu_id = ? AND peli_id = ?", usuario, pelicula);
    }

    private void exigirPatron(int usuario) {
        String plan = jdbc.queryForList("SELECT usu_espago FROM usuario WHERE usu_id = ? FOR SHARE",
                String.class, usuario).stream().findFirst().orElse("");
        if (!"PATRON".equals(plan)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El cambio de afiche es una función PATRON.");
        }
    }
}
