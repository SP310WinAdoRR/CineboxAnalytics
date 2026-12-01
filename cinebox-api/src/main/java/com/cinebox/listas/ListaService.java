package com.cinebox.listas;

import com.cinebox.comun.Api;
import com.cinebox.comun.NegocioException;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ListaService {
    static final String NO_ENCONTRADA = "No se encontró la lista.";
    private final ListaRepository repository;

    public ListaService(ListaRepository repository) {
        this.repository = repository;
    }

    public Lista buscar(int id) {
        return Api.require(repository.findById(id), NO_ENCONTRADA);
    }

    @Transactional
    public ListaResponse crearListaCompleta(CrearListaRequest data) {
        if (data.titulo() == null || data.titulo().isBlank()) {
            throw new NegocioException("Ingresa un título para la lista.");
        }
        if (data.peliculasIds() == null || data.peliculasIds().isEmpty()) {
            throw new NegocioException("La lista debe contener al menos una película.");
        }
        if (data.usuId() == null || data.usuId() <= 0) {
            throw new NegocioException("Selecciona un usuario válido.");
        }
        boolean publica = !Boolean.FALSE.equals(data.esPublica());
        validarVisibilidad(data.usuId(), publica);
        int listaId = repository.insertarCabecera(data, publica);

        // La FK se valida en cada INSERT. Un fallo tardío revierte tanto la cabecera como los detalles previos.
        int orden = 1;
        for (Integer peliId : data.peliculasIds()) {
            if (peliId == null || peliId <= 0) {
                throw new NegocioException("El identificador de película debe ser mayor que cero.");
            }
            repository.agregarPelicula(listaId, peliId, orden++);
        }
        return new ListaResponse(listaId, data.usuId(), data.titulo(), data.peliculasIds().size());
    }

    @Transactional
    public Lista actualizar(int id, ListaEdicion data) {
        if (data.titulo() == null || data.titulo().isBlank()) {
            throw new NegocioException("Ingresa un título para la lista.");
        }
        Lista actual = buscar(id);
        boolean publica = !Boolean.FALSE.equals(data.esPublica());
        validarVisibilidad(actual.usuId(), publica);
        return Api.require(repository.update(id, data, publica), NO_ENCONTRADA);
    }

    private void validarVisibilidad(int usuId, boolean publica) {
        if (publica) {
            return;
        }

        // El bloqueo compartido conserva el plan comprobado mientras se guarda la lista privada.
        // Si el usuario no existe, la FK del encabezado responde con conflicto.
        repository.bloquearYLeerPlan(usuId).ifPresent(plan -> {
            if (!"PATRON".equals(plan)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo PATRON puede guardar listas privadas.");
            }
        });
    }
}
