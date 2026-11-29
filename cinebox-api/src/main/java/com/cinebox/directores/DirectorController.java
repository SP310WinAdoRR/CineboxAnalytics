package com.cinebox.directores;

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
@RequestMapping("/directores")
public class DirectorController {
    private static final String NO_ENCONTRADO = "No se encontró el registro de director.";
    private final DirectorRepository repository;

    public DirectorController(DirectorRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Director> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Director buscar(@PathVariable int id) {
        return Api.require(repository.findById(id), NO_ENCONTRADO);
    }

    @PostMapping
    public ResponseEntity<Director> crear(@RequestBody DirectorEntrada data) {
        Director created = repository.create(data);
        return Api.created("/directores", created.dirId(), created);
    }

    @PutMapping("/{id}")
    public Director actualizar(@PathVariable int id, @RequestBody DirectorEntrada data) {
        return Api.require(repository.update(id, data), NO_ENCONTRADO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        return Api.deleted(repository.delete(id), NO_ENCONTRADO);
    }

}
