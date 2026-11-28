package com.cinebox.comun;

import java.net.URI;
import java.util.Optional;
import org.springframework.http.ResponseEntity;

public final class Api {
    private Api() {}

    public static <T> T require(Optional<T> result, String message) {
        return result.orElseThrow(() -> new NoEncontrado(message));
    }

    public static <T> ResponseEntity<T> created(String resource, int id, T body) {
        return ResponseEntity.created(URI.create(resource + "/" + id)).body(body);
    }

    public static ResponseEntity<Void> deleted(boolean deleted, String message) {
        if (!deleted) {
            throw new NoEncontrado(message);
        }
        return ResponseEntity.noContent().build();
    }

    public static final class NoEncontrado extends RuntimeException {
        public NoEncontrado(String message) {
            super(message);
        }
    }
}
