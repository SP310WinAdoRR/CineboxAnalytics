package com.cinebox.directores;

import java.time.LocalDate;

public record DirectorEntrada(
        String nombre,
        String pais,
        LocalDate fechaNacimiento,
        String bio
) {}
