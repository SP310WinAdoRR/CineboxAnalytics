package com.cinebox.resenas;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ResenaEntrada(
        Integer peliId,
        Integer usuId,
        Integer posterId,
        LocalDateTime fecha,
        BigDecimal score,
        Boolean esFavorita,
        String comentario,
        Boolean esSpoiler
) {}
