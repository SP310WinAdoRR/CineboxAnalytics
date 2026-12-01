package com.cinebox.afiches;

import com.cinebox.sesion.Sesion;
import com.cinebox.usuarios.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class AficheController {
    public record Eleccion(int aficheId) {}
    private final Sesion sesion;
    private final AficheService afiches;

    public AficheController(Sesion sesion, AficheService afiches) {
        this.sesion = sesion;
        this.afiches = afiches;
    }

    @GetMapping("/peliculas/afiches")
    public List<AficheService.Afiche> afiches(@RequestParam(required = false) Integer pelicula,
            HttpServletRequest request) {
        Usuario usuario = sesion.usuario(request).orElse(null);
        return afiches.visibles(usuario == null ? null : usuario.usuId(),
                usuario != null && "PATRON".equals(usuario.plan()), pelicula);
    }

    @PutMapping("/peliculas/{id}/afiche")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void elegir(@PathVariable int id, @RequestBody Eleccion entrada, HttpServletRequest request) {
        afiches.elegir(sesion.exigirUsuario(request).usuId(), id, entrada.aficheId());
    }

    @DeleteMapping("/peliculas/{id}/afiche")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecer(@PathVariable int id, HttpServletRequest request) {
        afiches.restablecer(sesion.exigirUsuario(request).usuId(), id);
    }
}
