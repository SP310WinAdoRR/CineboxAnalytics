package com.cinebox.usuarios;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;

public record UsuarioEntrada(
        String nombre, String correo,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String clave,
        LocalDate fechaNacimiento, String genero, String bio
) {
    @Override
    public String toString() {
        return "UsuarioEntrada[correo=" + correo + "]";
    }
}
