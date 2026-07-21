package com.example.domain.exception;

/**
 * Se lanza cuando se viola una invariante de negocio del dominio.
 * Excepción PURA de dominio: la capa REST la traducirá a HTTP 422.
 */
public class DomainValidationException extends RuntimeException {

    public DomainValidationException(String message) {
        super(message);
    }
}
