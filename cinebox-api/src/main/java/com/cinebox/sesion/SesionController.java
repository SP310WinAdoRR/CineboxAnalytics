package com.cinebox.sesion;

import com.cinebox.comun.Claves;
import com.cinebox.comun.NegocioException;
import com.cinebox.usuarios.Usuario;
import com.cinebox.usuarios.UsuarioEntrada;
import com.cinebox.usuarios.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/sesion")
public class SesionController {
    public record Inicio(String correo, String clave) {
        @Override
        public String toString() { return "Inicio"; }
    }
    public record Estado(Usuario usuario, String csrf) {}
    private record Credencial(int usuarioId, String hash) {}

    private final String hashAusente = Claves.hash("Credencial reservada para verificaciones internas");
    private final Sesion sesion;
    private final UsuarioService usuarios;
    private final JdbcTemplate jdbc;

    public SesionController(Sesion sesion, UsuarioService usuarios, JdbcTemplate jdbc) {
        this.sesion = sesion;
        this.usuarios = usuarios;
        this.jdbc = jdbc;
    }

    @GetMapping
    public Estado estado(HttpServletRequest request) {
        return new Estado(sesion.usuario(request).orElse(null), sesion.token(request.getSession(true)));
    }

    @PostMapping
    public Estado iniciar(@RequestBody Inicio entrada, HttpServletRequest request) {
        String correo = validarCorreo(entrada.correo());
        Credencial credencial = jdbc.query("""
                SELECT u.usu_id, c.clave_hash
                FROM usuario u JOIN usuariocredencial c USING (usu_id)
                WHERE u.usu_correo = ? OR (
                    lower(u.usu_correo) = lower(?) AND
                    (SELECT count(*) FROM usuario WHERE lower(usu_correo) = lower(?)) = 1)
                ORDER BY (u.usu_correo = ?) DESC
                LIMIT 1
                """, (rs, row) -> new Credencial(rs.getInt(1), rs.getString(2)),
                correo, correo, correo, correo).stream().findFirst().orElse(null);
        String clave = entrada.clave();
        if (clave == null || clave.length() > 128
                || !Claves.coincide(clave, credencial == null ? hashAusente : credencial.hash())
                || credencial == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Correo o contraseña incorrectos.");
        }
        sesion.iniciar(request, credencial.usuarioId());
        return estado(request);
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public Estado registrar(@RequestBody UsuarioEntrada entrada, HttpServletRequest request) {
        String nombre = entrada.nombre() == null ? "" : entrada.nombre().strip();
        if (nombre.isEmpty() || nombre.length() > 100 || entrada.clave() == null
                || entrada.clave().length() < 10 || entrada.clave().length() > 128
                || entrada.fechaNacimiento() == null
                || entrada.fechaNacimiento().isAfter(LocalDate.now().minusYears(13))) {
            throw new NegocioException("Revisa el nombre, la fecha de nacimiento y la contraseña (10 a 128 caracteres).");
        }
        String genero = entrada.genero() == null ? "Otro" : entrada.genero();
        if (!Set.of("Masculino", "Femenino", "No Binario", "Otro").contains(genero)) {
            throw new NegocioException("Selecciona un género válido.");
        }
        String correo = validarCorreo(entrada.correo()).toLowerCase(Locale.ROOT);
        if (Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM usuario WHERE lower(usu_correo) = ?)", Boolean.class, correo))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El correo ya está registrado.");
        }
        Usuario usuario = usuarios.crear(new UsuarioEntrada(nombre, correo,
                entrada.clave(), entrada.fechaNacimiento(), genero, null));
        sesion.iniciar(request, usuario.usuId());
        return estado(request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cerrar(HttpServletRequest request) {
        sesion.cerrar(request);
    }

    private static String validarCorreo(String valor) {
        String correo = valor == null ? "" : valor.strip();
        if (correo.length() > 150 || !correo.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new NegocioException("Ingresa un correo válido.");
        }
        return correo;
    }
}
