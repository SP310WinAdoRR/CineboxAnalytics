package com.cinebox.peliculas;

import java.time.LocalDate;

public record PeliculaEntrada(
        String peliTitulo,
        String peliIdioma,
        String peliPais,
        Integer peliDuracion,
        String peliBio,
        LocalDate peliFechaEstreno
) {}
