package com.cinebox.listas;

import java.util.List;

/** Peticion JSON para crear una lista completa con sus peliculas asociadas en una transaccion. */
public record CrearListaRequest(
        Integer usuId,
        String titulo,
        String descripcion,
        Boolean esPublica,
        List<Integer> peliculasIds
) {}
