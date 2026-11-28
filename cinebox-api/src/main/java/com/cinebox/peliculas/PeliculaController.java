package com.cinebox.peliculas;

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
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/peliculas")
public class PeliculaController {
    private static final String NO_ENCONTRADO = "No se encontró el registro de película.";
    private final PeliculaRepository repository;

    public PeliculaController(PeliculaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Pelicula> listar(
            @RequestParam(required = false) Integer limit,
            @RequestParam(defaultValue = "0") int offset) {
        if (limit == null) {
            return repository.findAll();
        }
        if (limit <= 0 || offset < 0) {
            throw new com.cinebox.comun.NegocioException("Los parámetros de paginación deben ser válidos (limit > 0, offset >= 0).");
        }
        return repository.findAll(limit, offset);
    }

    @GetMapping("/{id}")
    public Pelicula buscar(@PathVariable int id) {
        return Api.require(repository.findById(id), NO_ENCONTRADO);
    }

    @PostMapping
    public ResponseEntity<Pelicula> crear(@RequestBody PeliculaEntrada data) {
        Pelicula created = repository.create(data);
        return Api.created("/peliculas", created.peliId(), created);
    }

    @PutMapping("/{id}")
    public Pelicula actualizar(@PathVariable int id, @RequestBody PeliculaEntrada data) {
        return Api.require(repository.update(id, data), NO_ENCONTRADO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        return Api.deleted(repository.delete(id), NO_ENCONTRADO);
    }

    @GetMapping("/catalogo")
    public List<PeliculaCatalogo> catalogo(@RequestParam(defaultValue = "") String titulo) {
        return repository.catalogo(titulo);
    }

    @GetMapping("/mejor-calificadas")
    public List<PeliculaCatalogo> mejorCalificadas() {
        return repository.mejorCalificadas();
    }
}
