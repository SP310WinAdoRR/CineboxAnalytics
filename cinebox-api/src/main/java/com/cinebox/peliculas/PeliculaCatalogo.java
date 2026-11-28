package com.cinebox.peliculas;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PeliculaCatalogo(
        int peliId,
        String peliTitulo,
        String peliIdioma,
        String peliPais,
        Integer peliDuracion,
        LocalDate peliFechaEstreno,
        String directores,
        String productoras,
        BigDecimal promedioCalificacion,
        long totalReviews
) {}
