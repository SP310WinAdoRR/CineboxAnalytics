package com.cinebox.usuarios;

import com.cinebox.listas.Lista;
import com.cinebox.listas.ListaRepository;
import com.cinebox.resenas.Resena;
import com.cinebox.resenas.ResenaRepository;
import com.cinebox.sesion.Sesion;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mi")
public class MiCuentaController {
    public record FavoritasEntrada(List<Integer> peliculasIds) {}
    public record FavoritaEntrada(Integer peliId) {}

    private final Sesion sesion;
    private final UsuarioService servicio;
    private final UsuarioRepository usuarios;
    private final ListaRepository listas;
    private final ResenaRepository resenas;

    public MiCuentaController(Sesion sesion, UsuarioService servicio, UsuarioRepository usuarios,
            ListaRepository listas, ResenaRepository resenas) {
        this.sesion = sesion;
        this.servicio = servicio;
        this.usuarios = usuarios;
        this.listas = listas;
        this.resenas = resenas;
    }

    @GetMapping("/listas")
    public List<Lista> listas(HttpServletRequest request) {
        return listas.findByUsuario(usuario(request));
    }

    @GetMapping("/resenas")
    public List<Resena> resenas(HttpServletRequest request) {
        return resenas.findByUsuario(usuario(request));
    }

    @GetMapping("/auditoria")
    public List<CambioPlan> auditoria(HttpServletRequest request) {
        return usuarios.auditoria(usuario(request));
    }

    @GetMapping("/favoritas")
    public List<Favorita> favoritas(HttpServletRequest request) {
        return usuarios.favoritas(usuario(request));
    }

    @PutMapping("/favoritas")
    public List<Favorita> top4(@RequestBody FavoritasEntrada entrada, HttpServletRequest request) {
        return servicio.configurarTop4(usuario(request), entrada.peliculasIds());
    }

    @PostMapping("/favoritas")
    @ResponseStatus(HttpStatus.CREATED)
    public Favorita agregar(@RequestBody FavoritaEntrada entrada, HttpServletRequest request) {
        return servicio.agregarFavorita(usuario(request), entrada.peliId());
    }

    @DeleteMapping("/favoritas/{pelicula}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(@PathVariable int pelicula, HttpServletRequest request) {
        usuarios.quitarFavorita(usuario(request), pelicula);
    }

    private int usuario(HttpServletRequest request) {
        return sesion.exigirUsuario(request).usuId();
    }
}
