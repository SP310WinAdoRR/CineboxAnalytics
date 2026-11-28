package com.cinebox.usuarios;

import com.cinebox.comun.Api;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    public record PlanEntrada(String plan) {}
    public record FavoritasEntrada(List<Integer> peliculasIds) {}
    public record FavoritaEntrada(Integer peliId) {}

    private final UsuarioRepository repository;
    private final UsuarioService service;

    public UsuarioController(UsuarioRepository repository, UsuarioService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping
    public List<Usuario> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Usuario buscar(@PathVariable int id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@RequestBody UsuarioEntrada data) {
        Usuario created = service.crear(data);
        return Api.created("/usuarios", created.usuId(), created);
    }

    @PutMapping("/{id}")
    public Usuario actualizar(@PathVariable int id, @RequestBody UsuarioEntrada data) {
        return service.actualizar(id, data);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        return Api.deleted(repository.delete(id), UsuarioService.NO_ENCONTRADO);
    }

    @PutMapping("/{id}/plan")
    public Usuario cambiarPlan(@PathVariable int id, @RequestBody PlanEntrada data) {
        return service.cambiarPlan(id, data.plan());
    }

    @GetMapping("/{id}/auditoria")
    public List<CambioPlan> auditoria(@PathVariable int id) {
        service.buscar(id);
        return repository.auditoria(id);
    }

    @GetMapping("/{id}/favoritas")
    public List<Favorita> favoritas(@PathVariable int id) {
        service.buscar(id);
        return repository.favoritas(id);
    }

    @PutMapping("/{id}/favoritas")
    public List<Favorita> top4(@PathVariable int id, @RequestBody FavoritasEntrada data) {
        return service.configurarTop4(id, data.peliculasIds());
    }

    @PostMapping("/{id}/favoritas")
    public ResponseEntity<Favorita> agregarFavorita(@PathVariable int id, @RequestBody FavoritaEntrada data) {
        return ResponseEntity.status(201).body(service.agregarFavorita(id, data.peliId()));
    }
}
