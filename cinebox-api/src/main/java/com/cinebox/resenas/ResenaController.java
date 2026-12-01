package com.cinebox.resenas;

import com.cinebox.comun.Api;
import com.cinebox.comun.NegocioException;
import com.cinebox.sesion.Sesion;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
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
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/reviews")
public class ResenaController {
    private static final String NO_ENCONTRADO = "No se encontró el registro de reseña.";
    private final ResenaRepository repository;

    private final Sesion sesion;

    public ResenaController(ResenaRepository repository, Sesion sesion) {
        this.repository = repository;
        this.sesion = sesion;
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
    public ResponseEntity<Resena> crear(@RequestBody ResenaEntrada data, HttpServletRequest request) {
        int usuario = sesion.exigirUsuario(request).usuId();
        verificarAutor(data.usuId(), usuario);
        Resena created = repository.create(entrada(data, data.peliId(), usuario, null));
        return Api.created("/reviews", created.reviewId(), created);
    }

    @PutMapping("/{id}")
    public Resena actualizar(@PathVariable int id, @RequestBody ResenaEntrada data, HttpServletRequest request) {
        int usuario = sesion.exigirUsuario(request).usuId();
        verificarAutor(data.usuId(), usuario);
        Resena actual = buscar(id);
        verificarAutor(actual.usuId(), usuario);
        if (data.peliId() != null && !data.peliId().equals(actual.peliId())) {
            throw new NegocioException("No puedes cambiar la película de una reseña.");
        }
        return Api.require(repository.update(id, entrada(data, actual.peliId(), usuario, actual.posterId())),
                NO_ENCONTRADO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable int id, HttpServletRequest request) {
        int usuario = sesion.exigirUsuario(request).usuId();
        verificarAutor(buscar(id).usuId(), usuario);
        return Api.deleted(repository.delete(id, usuario), NO_ENCONTRADO);
    }

    private static void verificarAutor(Integer indicado, int usuario) {
        if (indicado != null && indicado != usuario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo puedes gestionar tus reseñas.");
        }
    }

    private static ResenaEntrada entrada(ResenaEntrada data, Integer pelicula, int usuario, Integer afiche) {
        BigDecimal score = data.score();
        if (pelicula == null || pelicula <= 0 || score == null || score.compareTo(new BigDecimal("0.5")) < 0
                || score.compareTo(BigDecimal.valueOf(5)) > 0
                || score.remainder(new BigDecimal("0.5")).signum() != 0) {
            throw new NegocioException("Selecciona una película y una calificación entre media y cinco estrellas.");
        }
        if (data.comentario() != null && data.comentario().length() > 4000) {
            throw new NegocioException("La reseña admite hasta 4000 caracteres.");
        }
        return new ResenaEntrada(pelicula, usuario, afiche, null, score, null,
                data.comentario(), data.esSpoiler());
    }

    @GetMapping(params = "peliculaId")
    public List<Resena> porPelicula(@RequestParam int peliculaId) {
        return repository.findByPelicula(peliculaId);
    }
}
