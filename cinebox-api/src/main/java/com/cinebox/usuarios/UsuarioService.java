package com.cinebox.usuarios;

import com.cinebox.comun.Api;
import com.cinebox.comun.Claves;
import com.cinebox.comun.NegocioException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    static final String NO_ENCONTRADO = "No se encontró el usuario.";
    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario buscar(int id) {
        return Api.require(repository.findById(id), NO_ENCONTRADO);
    }

    @Transactional
    public Usuario crear(UsuarioEntrada data) {
        return repository.create(data, Claves.hash(data.clave()));
    }

    @Transactional
    public Usuario actualizar(int id, UsuarioEntrada data) {
        buscar(id);
        String hash = data.clave() == null ? null : Claves.hash(data.clave());
        return Api.require(repository.update(id, data, hash), NO_ENCONTRADO);
    }

    @Transactional
    public Usuario cambiarPlan(int id, String plan) {
        if (plan == null || plan.isBlank()) {
            throw new NegocioException("Selecciona un plan válido (GRATUITO o PATRON).");
        }
        repository.cambiarPlan(id, plan.strip());
        return buscar(id);
    }

    @Transactional
    public List<Favorita> configurarTop4(int id, List<Integer> peliculas) {
        if (peliculas == null || peliculas.size() != 4) {
            throw new NegocioException("Selecciona exactamente cuatro películas.");
        }
        repository.configurarTop4(id, peliculas);
        return repository.favoritas(id);
    }

    @Transactional
    public Favorita agregarFavorita(int id, Integer peliId) {
        if (peliId == null || peliId <= 0) {
            throw new NegocioException("Selecciona una película válida.");
        }
        if (!repository.bloquear(id)) {
            throw new Api.NoEncontrado(NO_ENCONTRADO);
        }
        int posicion = repository.insertarFavorita(id, peliId);
        return repository.favoritas(id).stream()
                .filter(favorita -> favorita.posicion() == posicion)
                .findFirst().orElseThrow();
    }
}
