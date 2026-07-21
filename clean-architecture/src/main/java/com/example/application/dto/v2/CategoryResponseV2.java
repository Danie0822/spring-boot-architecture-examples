package com.example.application.dto.v2;

import com.example.domain.model.Category;

import java.time.LocalDateTime;

/**
 * DTO de salida de la API **v2**: expone el nuevo campo 'priority'.
 */
public record CategoryResponseV2(
        Long id,
        String name,
        String description,
        boolean active,
        int priority,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    /** Construye la respuesta v2 desde la entidad de dominio. */
    public static CategoryResponseV2 from(Category category) {
        return new CategoryResponseV2(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.isActive(),
                category.getPriority(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
