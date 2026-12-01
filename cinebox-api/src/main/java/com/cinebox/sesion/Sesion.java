package com.cinebox.sesion;

import com.cinebox.usuarios.Usuario;
import com.cinebox.usuarios.UsuarioRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class Sesion {
    private static final String USUARIO = "usuarioId";
    private static final String CSRF = "cineboxCsrf";
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UsuarioRepository usuarios;

    public Sesion(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public Optional<Usuario> usuario(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object id = session == null ? null : session.getAttribute(USUARIO);
        return id instanceof Integer usuarioId ? usuarios.findById(usuarioId) : Optional.empty();
    }

    public Usuario exigirUsuario(HttpServletRequest request) {
        return usuario(request).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Inicia sesión para continuar."));
    }

    public String token(HttpSession session) {
        synchronized (session) {
            if (session.getAttribute(CSRF) instanceof String actual) {
                return actual;
            }
            byte[] bytes = new byte[32];
            RANDOM.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF, token);
            return token;
        }
    }

    public boolean tokenValido(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        String recibido = request.getHeader("X-CineBox-CSRF");
        return session != null && recibido != null && recibido.length() == 43
                && session.getAttribute(CSRF) instanceof String token
                && MessageDigest.isEqual(token.getBytes(StandardCharsets.US_ASCII),
                        recibido.getBytes(StandardCharsets.US_ASCII));
    }

    public void iniciar(HttpServletRequest request, int usuarioId) {
        cerrar(request);
        request.getSession(true).setAttribute(USUARIO, usuarioId);
    }

    public void cerrar(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
