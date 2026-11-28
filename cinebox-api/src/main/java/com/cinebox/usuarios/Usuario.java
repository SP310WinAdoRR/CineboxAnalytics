package com.cinebox.usuarios;

import java.time.LocalDate;

public record Usuario(
        int usuId, String nombre, String correo, LocalDate fechaNacimiento,
        String genero, String bio, String plan, LocalDate fechaRegistro
) {}
