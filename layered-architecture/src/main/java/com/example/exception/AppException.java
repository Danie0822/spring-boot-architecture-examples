package com.example.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Excepción unificada de la aplicación con tipo y status HTTP.
 * Mismo patrón que el proyecto bookshop. Métodos factory para
 * cada categoría de error semántico.
 */
@Getter
public class AppException extends RuntimeException {
    private final ErrorType type;
    private final HttpStatus status;

    public AppException(ErrorType type, String message) {
        super(message);
        this.type = type;
        this.status = type.getStatus();
    }

    public enum ErrorType {
        NOT_FOUND(HttpStatus.NOT_FOUND),
        DUPLICATE(HttpStatus.CONFLICT),
        UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
        FORBIDDEN(HttpStatus.FORBIDDEN),
        BAD_REQUEST(HttpStatus.BAD_REQUEST);

        @Getter
        private final HttpStatus status;

        ErrorType(HttpStatus status) {
            this.status = status;
        }
    }

    public static AppException notFound(String message) {
        return new AppException(ErrorType.NOT_FOUND, message);
    }

    public static AppException duplicate(String message) {
        return new AppException(ErrorType.DUPLICATE, message);
    }

    public static AppException unauthorized(String message) {
        return new AppException(ErrorType.UNAUTHORIZED, message);
    }

    public static AppException forbidden(String message) {
        return new AppException(ErrorType.FORBIDDEN, message);
    }

    public static AppException badRequest(String message) {
        return new AppException(ErrorType.BAD_REQUEST, message);
    }
}
