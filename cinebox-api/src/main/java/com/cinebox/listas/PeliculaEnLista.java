package com.cinebox.listas;

public record PeliculaEnLista(
        int listaId,
        int peliId,
        String peliTitulo,
        String peliIdioma,
        int peliDuracion,
        int ordenEnLista
) {}
