package com.example.infrastructure.adapter.in.rest;

import com.example.domain.exception.CategoryNotFoundException;
import com.example.domain.exception.DomainValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Traducción centralizada de excepciones del hexágono a respuestas HTTP.
 * Sirve a AMBOS adaptadores REST (v1 y v2) con un contrato de error único.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Contrato de error uniforme para todos los consumidores de la API. */
    public record ApiError(LocalDateTime timestamp, int status, String error, List<String> details) {
    }

    /** Recurso inexistente → 404. */
    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(CategoryNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, List.of(ex.getMessage()));
    }

    /** Violación de regla de negocio → 422 Unprocessable Entity. */
    @ExceptionHandler(DomainValidationException.class)
    public ResponseEntity<ApiError> handleDomainValidation(DomainValidationException ex) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, List.of(ex.getMessage()));
    }

    /** Error de formato en el DTO (Bean Validation) → 400 Bad Request. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleBeanValidation(MethodArgumentNotValidException ex) {
        List<String> details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return build(HttpStatus.BAD_REQUEST, details);
    }

    private ResponseEntity<ApiError> build(HttpStatus status, List<String> details) {
        return ResponseEntity.status(status)
                .body(new ApiError(LocalDateTime.now(), status.value(), status.getReasonPhrase(), details));
    }
}
