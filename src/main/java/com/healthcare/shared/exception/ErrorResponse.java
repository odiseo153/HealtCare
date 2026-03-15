package com.healthcare.shared.exception;

import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

// shared/exception/ErrorResponse.java
@Getter
@Builder
public class ErrorResponse {
    private int                 status;
    private String              error;
    private String              message;
    private Map<String, String> errors;        // para errores de validación / detalles extra
    private String              path;          // endpoint donde ocurrió el error
    private String              exceptionType; // clase de excepción (útil en desarrollo)
    private LocalDateTime       timestamp;
}
