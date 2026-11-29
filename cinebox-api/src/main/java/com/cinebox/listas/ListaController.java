package com.cinebox.listas;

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
@RequestMapping("/listas")
public class ListaController {
    private final ListaService service;
    private final ListaRepository repository;

    public ListaController(ListaService service, ListaRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @GetMapping
    public List<Lista> listar() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public Lista buscar(@PathVariable int id) {
        return service.buscar(id);
    }

    @GetMapping("/usuario/{id}")
    public List<Lista> listarPorUsuario(@PathVariable int id) {
        return repository.findByUsuario(id);
    }

    @GetMapping("/{id}/peliculas")
    public List<PeliculaEnLista> detalle(@PathVariable int id) {
        service.buscar(id);
        return repository.findPeliculasDeLista(id);
    }

    @PostMapping({"", "/completa"})
    public ResponseEntity<ListaResponse> crearCompleta(@RequestBody CrearListaRequest data) {
        ListaResponse creada = service.crearListaCompleta(data);
        return Api.created("/listas", creada.listaId(), creada);
    }

    @PutMapping("/{id}")
    public Lista actualizar(@PathVariable int id, @RequestBody ListaEdicion data) {
        return service.actualizar(id, data);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id) {
        return Api.deleted(repository.delete(id), ListaService.NO_ENCONTRADA);
    }

}
