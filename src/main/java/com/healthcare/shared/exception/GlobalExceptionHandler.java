// shared/exception/GlobalExceptionHandler.java
package com.healthcare.shared.exception;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.security.SignatureException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // ── 400 — Validaciones (@Valid) ───────────────────────────────────────────
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(
            MethodArgumentNotValidException ex, HttpServletRequest request) {

        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String field   = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });

        String objectName = ex.getBindingResult().getObjectName();
        log.warn("[400] Validation failed on '{}' | {} {} | fields: {}",
                objectName, request.getMethod(), request.getRequestURI(), errors);

        return buildResponse(HttpStatus.BAD_REQUEST,
                "Validation failed on '" + objectName + "'", errors, request, ex);
    }

    // ── 400 — Constraint violations (path vars, query params con @Validated) ──
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handleConstraintViolation(
            ConstraintViolationException ex, HttpServletRequest request) {

        Map<String, String> errors = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getMessage(),
                        (a, b) -> a
                ));

        log.warn("[400] Constraint violation | {} {} | violations: {}",
                request.getMethod(), request.getRequestURI(), errors);

        return buildResponse(HttpStatus.BAD_REQUEST, "Constraint violation", errors, request, ex);
    }

    // ── 400 — Parámetros de URL mal formados ──────────────────────────────────
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {

        String requiredType = ex.getRequiredType() != null
                ? ex.getRequiredType().getSimpleName() : "unknown";
        String message = String.format(
                "Parameter '%s' received value '%s' but expected type '%s'",
                ex.getName(), ex.getValue(), requiredType);

        log.warn("[400] Type mismatch | {} {} | {}", request.getMethod(), request.getRequestURI(), message);

        return buildResponse(HttpStatus.BAD_REQUEST, message, null, request, ex);
    }

    // ── 400 — JSON mal formado ────────────────────────────────────────────────
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(
            HttpMessageNotReadableException ex, HttpServletRequest request) {

        String detail  = ex.getMostSpecificCause().getMessage();
        String message = "Malformed JSON request";

        if (detail != null) {
            // Recorta mensajes muy largos de Jackson pero mantiene la parte útil
            message = detail.length() > 250 ? detail.substring(0, 250) + "..." : detail;
        }

        log.warn("[400] Malformed JSON | {} {} | {}", request.getMethod(), request.getRequestURI(), detail);

        return buildResponse(HttpStatus.BAD_REQUEST, message, null, request, ex);
    }

    // ── 400 — Parámetros requeridos faltantes ─────────────────────────────────
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParams(
            MissingServletRequestParameterException ex, HttpServletRequest request) {

        String message = String.format("Required parameter '%s' of type '%s' is missing",
                ex.getParameterName(), ex.getParameterType());

        log.warn("[400] Missing param | {} {} | {}", request.getMethod(), request.getRequestURI(), message);

        return buildResponse(HttpStatus.BAD_REQUEST, message, null, request, ex);
    }

    // ── 400 — Violación de constraints de JPA ─────────────────────────────────
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrity(
            DataIntegrityViolationException ex, HttpServletRequest request) {

        String rootMsg = ex.getMostSpecificCause().getMessage();
        String message = "Database constraint violation";
        Map<String, String> details = null;

        if (rootMsg != null) {
            Matcher duplicateMatcher = Pattern
                    .compile("Duplicate entry '(.+?)' for key '(.+?)'")
                    .matcher(rootMsg);

            Matcher nullMatcher = Pattern
                    .compile("Column '(.+?)' cannot be null")
                    .matcher(rootMsg);

            if (duplicateMatcher.find()) {
                String value   = duplicateMatcher.group(1);
                String keyName = duplicateMatcher.group(2).replaceAll(".*\\.", ""); // quita prefijo tabla
                message = String.format("Value '%s' already exists for field '%s'", value, keyName);
                details = Map.of("field", keyName, "duplicateValue", value);

            } else if (rootMsg.contains("Cannot delete") || rootMsg.contains("foreign key constraint")) {
                message = "Cannot delete record because it has associated data";

            } else if (nullMatcher.find()) {
                String col = nullMatcher.group(1);
                message = String.format("Required field '%s' cannot be null", col);
                details = Map.of("field", col);
            }
        }

        log.warn("[400] Data integrity | {} {} | {}", request.getMethod(), request.getRequestURI(), rootMsg);

        return buildResponse(HttpStatus.BAD_REQUEST, message, details, request, ex);
    }

    // ── 400 — Argumento ilegal ────────────────────────────────────────────────
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex, HttpServletRequest request) {

        log.warn("[400] Illegal argument | {} {} | {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), null, request, ex);
    }

    // ── 401 — Credenciales inválidas (login fallido) ──────────────────────────
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(
            BadCredentialsException ex, HttpServletRequest request) {

        log.warn("[401] Bad credentials | {} {}", request.getMethod(), request.getRequestURI());

        return buildResponse(HttpStatus.UNAUTHORIZED, "Invalid email or password", null, request, ex);
    }

    // ── 401 — Token JWT inválido o expirado ───────────────────────────────────
    @ExceptionHandler({
            ExpiredJwtException.class,
            MalformedJwtException.class,
            SignatureException.class,
            UnsupportedJwtException.class
    })
    public ResponseEntity<ErrorResponse> handleJwtExceptions(Exception ex, HttpServletRequest request) {

        String message = "Invalid token";
        Map<String, String> details = null;

        if (ex instanceof ExpiredJwtException expired) {
            message = "Token has expired";
            if (expired.getClaims() != null && expired.getClaims().getExpiration() != null) {
                details = Map.of("expiredAt", expired.getClaims().getExpiration().toString());
            }
        } else if (ex instanceof MalformedJwtException) {
            message = "Token is malformed";
        } else if (ex instanceof SignatureException) {
            message = "Token signature is invalid";
        } else if (ex instanceof UnsupportedJwtException) {
            message = "Token type is not supported";
        }

        log.warn("[401] JWT error | {} {} | {}", request.getMethod(), request.getRequestURI(), message);

        return buildResponse(HttpStatus.UNAUTHORIZED, message, details, request, ex);
    }

    // ── 401 — No autenticado ──────────────────────────────────────────────────
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleAuthenticationException(
            AuthenticationException ex, HttpServletRequest request) {

        log.warn("[401] Authentication required | {} {} | {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.UNAUTHORIZED,
                "Authentication required: " + ex.getMessage(), null, request, ex);
    }

    // ── 403 — Sin permisos ────────────────────────────────────────────────────
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(
            AccessDeniedException ex, HttpServletRequest request) {

        log.warn("[403] Access denied | {} {}", request.getMethod(), request.getRequestURI());

        return buildResponse(HttpStatus.FORBIDDEN,
                "You don't have permission to access this resource", null, request, ex);
    }

    // ── 404 — Recurso no encontrado ───────────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {

        log.warn("[404] Resource not found | {} {} | {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.NOT_FOUND, ex.getMessage(), null, request, ex);
    }

    // ── 404 — Ruta no encontrada ──────────────────────────────────────────────
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNoResourceFound(
            NoResourceFoundException ex, HttpServletRequest request) {

        String message = String.format("Route not found: %s /%s", ex.getHttpMethod(), ex.getResourcePath());
        log.warn("[404] {}", message);

        return buildResponse(HttpStatus.NOT_FOUND, message, null, request, ex);
    }

    // ── 405 — Método HTTP no permitido ────────────────────────────────────────
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex, HttpServletRequest request) {

        String message = String.format("Method '%s' is not allowed on '%s'. Allowed: %s",
                ex.getMethod(), request.getRequestURI(), ex.getSupportedHttpMethods());

        log.warn("[405] {}", message);

        return buildResponse(HttpStatus.METHOD_NOT_ALLOWED, message, null, request, ex);
    }

    // ── 415 — Content-Type no soportado ──────────────────────────────────────
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {

        String message = String.format("Content-Type '%s' is not supported. Supported: %s",
                ex.getContentType(), ex.getSupportedMediaTypes());

        log.warn("[415] {} | {} {}", message, request.getMethod(), request.getRequestURI());

        return buildResponse(HttpStatus.UNSUPPORTED_MEDIA_TYPE, message, null, request, ex);
    }

    // ── 422 — Regla de negocio violada ────────────────────────────────────────
    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ErrorResponse> handleBusinessRule(
            BusinessRuleException ex, HttpServletRequest request) {

        log.warn("[422] Business rule | {} {} | {}", request.getMethod(), request.getRequestURI(), ex.getMessage());

        return buildResponse(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), null, request, ex);
    }

    // ── 500 — Uso incorrecto del API de datos (ej: sort por campo inexistente) ─
    @ExceptionHandler(InvalidDataAccessApiUsageException.class)
    public ResponseEntity<ErrorResponse> handleInvalidDataAccessApiUsage(
            InvalidDataAccessApiUsageException ex, HttpServletRequest request) {

        String cause = ex.getMostSpecificCause().getMessage();
        log.error("[500] InvalidDataAccessApiUsageException | {} {} | cause: {}",
                request.getMethod(), request.getRequestURI(), cause, ex);

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "Data access error: " + cause, null, request, ex);
    }

    // ── 500 — Cualquier otra excepción no manejada ────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(
            Exception ex, HttpServletRequest request) {

        log.error("[500] Unhandled {} | {} {} | {}",
                ex.getClass().getSimpleName(), request.getMethod(), request.getRequestURI(),
                ex.getMessage(), ex);

        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.", null, request, ex);
    }

    // ── Builder de respuesta ──────────────────────────────────────────────────
    private ResponseEntity<ErrorResponse> buildResponse(
            HttpStatus status, String message, Map<String, String> errors,
            HttpServletRequest request, Exception ex) {

        ErrorResponse body = ErrorResponse.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .errors(errors)
                .path(request.getRequestURI())
                .exceptionType(ex.getClass().getSimpleName())
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.status(status).body(body);
    }
}
