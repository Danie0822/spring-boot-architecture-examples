package com.example.application.dto.v1;

import com.example.domain.model.Category;

import java.time.LocalDateTime;

/**
 * DTO de salida de la API **v1**: NO expone 'priority' (ese campo nació en v2).
 * Así, los consumidores antiguos no se enteran del cambio: retrocompatibilidad.
 */
public record CategoryResponseV1(
        Long id,
        String name,
        String description,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /** Construye la respuesta v1 desde la entidad de dominio. */
    public static CategoryResponseV1 from(Category category) {
        return new CategoryResponseV1(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
