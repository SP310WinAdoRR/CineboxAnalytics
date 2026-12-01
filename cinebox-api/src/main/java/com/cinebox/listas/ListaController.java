package com.cinebox.listas;

import com.cinebox.comun.Api;
import com.cinebox.sesion.Sesion;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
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

    private final Sesion sesion;

    public ListaController(ListaService service, ListaRepository repository, Sesion sesion) {
        this.service = service;
        this.repository = repository;
        this.sesion = sesion;
    }

    @GetMapping
    public List<Lista> listar() {
        return repository.findPublicas();
    }

    @GetMapping("/{id}")
    public Lista buscar(@PathVariable int id, HttpServletRequest request) {
        Lista lista = service.buscar(id);
        if (!lista.listaEsPublica() && sesion.usuario(request).stream().noneMatch(u -> u.usuId() == lista.usuId())) {
            throw new Api.NoEncontrado(ListaService.NO_ENCONTRADA);
        }
        return lista;
    }

    @GetMapping("/usuario/{id}")
    public List<Lista> listarPorUsuario(@PathVariable int id, HttpServletRequest request) {
        boolean propia = sesion.usuario(request).stream().anyMatch(u -> u.usuId() == id);
        return repository.findByUsuario(id).stream().filter(lista -> propia || lista.listaEsPublica()).toList();
    }

    @GetMapping("/{id}/peliculas")
    public List<PeliculaEnLista> detalle(@PathVariable int id, HttpServletRequest request) {
        buscar(id, request);
        return repository.findPeliculasDeLista(id);
    }

    @PostMapping({"", "/completa"})
    public ResponseEntity<ListaResponse> crearCompleta(@RequestBody CrearListaRequest data, HttpServletRequest request) {
        int usuario = sesion.exigirUsuario(request).usuId();
        if (data.usuId() != null && data.usuId() != usuario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes crear listas en tu propia cuenta.");
        }
        ListaResponse creada = service.crearListaCompleta(new CrearListaRequest(usuario,
                data.titulo(), data.descripcion(), data.esPublica(), data.peliculasIds()));
        return Api.created("/listas", creada.listaId(), creada);
    }

    @PutMapping("/{id}")
    public Lista actualizar(@PathVariable int id, @RequestBody ListaEdicion data, HttpServletRequest request) {
        exigirPropietario(id, request);
        return service.actualizar(id, data);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id, HttpServletRequest request) {
        exigirPropietario(id, request);
        return Api.deleted(repository.delete(id), ListaService.NO_ENCONTRADA);
    }

    private void exigirPropietario(int id, HttpServletRequest request) {
        int usuario = sesion.exigirUsuario(request).usuId();
        if (buscar(id, request).usuId() != usuario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes gestionar tus listas.");
        }
    }

}
