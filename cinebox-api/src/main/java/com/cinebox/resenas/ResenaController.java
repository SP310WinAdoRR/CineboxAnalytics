package com.cinebox.resenas;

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
@RequestMapping("/reviews")
public class ResenaController {
    private static final String NO_ENCONTRADO = "No se encontró el registro de reseña.";
    private final ResenaRepository repository;

    public ResenaController(ResenaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Resena> listar(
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
    public Resena buscar(@PathVariable int id) {
        return Api.require(repository.findById(id), NO_ENCONTRADO);
    }

    @PostMapping
    public ResponseEntity<Resena> crear(@RequestBody ResenaEntrada data) {
        Resena created = repository.create(data);
        return Api.created("/reviews", created.reviewId(), created);
    }

    @PutMapping("/{id}")
    public Resena actualizar(@PathVariable int id, @RequestBody ResenaEntrada data) {
        return Api.require(repository.update(id, data), NO_ENCONTRADO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        return Api.deleted(repository.delete(id), NO_ENCONTRADO);
    }

    @GetMapping(params = "peliculaId")
    public List<Resena> porPelicula(@RequestParam int peliculaId) {
        return repository.findByPelicula(peliculaId);
    }
}
