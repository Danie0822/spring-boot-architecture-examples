package com.example.infrastructure.adapter.in.rest.v1.dto;

import com.example.domain.model.Category;

import java.time.LocalDateTime;

/**
 * DTO propio del adaptador REST **v1**: NO expone 'priority' (ese campo nació en v2).
 * Los consumidores antiguos no se enteran del cambio: retrocompatibilidad.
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
