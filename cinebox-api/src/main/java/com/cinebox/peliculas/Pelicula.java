package com.cinebox.peliculas;

import java.time.LocalDate;

public record Pelicula(
        int peliId,
        String peliTitulo,
        String peliIdioma,
        String peliPais,
        Integer peliDuracion,
        String peliBio,
        LocalDate peliFechaEstreno
) {}
