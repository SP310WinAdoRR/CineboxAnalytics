package com.cinebox.listas;

import java.time.LocalDate;

public record Lista(
        int listaId, int usuId, String listaTitulo, String listaDescripcion,
        boolean listaEsPublica, LocalDate listaFechaCreacion
) {}
