package com.cinebox.usuarios;

import java.time.LocalDateTime;

public record CambioPlan(int audId, String planAnterior, String planNuevo, LocalDateTime fecha) {}
