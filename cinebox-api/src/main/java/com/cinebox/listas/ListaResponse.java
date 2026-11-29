package com.cinebox.listas;

/** Respuesta tras crear una lista personalizada completa. */
public record ListaResponse(
        int listaId,
        int usuId,
        String titulo,
        int peliculasAgregadas
) {}
