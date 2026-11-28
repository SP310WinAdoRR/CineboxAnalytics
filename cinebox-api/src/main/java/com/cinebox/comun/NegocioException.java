package com.cinebox.comun;

/** Error de regla de negocio validada en Java -> 400 Bad Request (tambien dispara rollback). */
public class NegocioException extends RuntimeException {

    public NegocioException(String message) {
        super(message);
    }
}
