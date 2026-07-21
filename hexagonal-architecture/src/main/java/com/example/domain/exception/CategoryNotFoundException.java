package com.example.domain.exception;

/**
 * Se lanza cuando se busca una categoría que no existe.
 * El adaptador REST la traducirá a HTTP 404.
 */
public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(Long id) {
        super("No existe una categoría con id=" + id);
    }
}
