package com.cinebox.comun;

import java.sql.SQLException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ManejadorErrores {
    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(ResponseStatusException.class)
    ResponseEntity<Map<String, String>> acceso(ResponseStatusException error) {
        return response(HttpStatus.valueOf(error.getStatusCode().value()), error.getReason());
    }

    @ExceptionHandler(NegocioException.class)
    ResponseEntity<Map<String, String>> negocio(NegocioException error) {
        return response(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(Api.NoEncontrado.class)
    ResponseEntity<Map<String, String>> noEncontrado(Api.NoEncontrado error) {
        return response(HttpStatus.NOT_FOUND, error.getMessage());
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<Map<String, String>> entradaInvalida() {
        return response(HttpStatus.BAD_REQUEST, "Revisa los campos y formatos de la solicitud.");
    }

    @ExceptionHandler(DataAccessException.class)
    ResponseEntity<Map<String, String>> baseDeDatos(DataAccessException error) {
        if (error.getMostSpecificCause() instanceof SQLException sql) {
            String state = sql.getSQLState();
            if ("P0001".equals(state)) {
                return response(HttpStatus.BAD_REQUEST, primeraLinea(sql));
            }
            if (state != null && (state.startsWith("23") || "22001".equals(state) || "22003".equals(state))) {
                return response(HttpStatus.CONFLICT, primeraLinea(sql));
            }
        }
        LOG.error("Error inesperado de acceso a la base de datos", error);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "No fue posible completar la operación.");
    }

    private static String primeraLinea(SQLException error) {
        return error.getMessage().lines().findFirst().orElse("Error de PostgreSQL").replaceFirst("^ERROR: ", "");
    }

    private static ResponseEntity<Map<String, String>> response(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("error", message));
    }
}
