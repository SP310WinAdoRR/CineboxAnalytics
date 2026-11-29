package com.cinebox.directores;

import java.time.LocalDate;

public record Director(
        int dirId,
        String nombre,
        String pais,
        LocalDate fechaNacimiento,
        String bio
) {}
