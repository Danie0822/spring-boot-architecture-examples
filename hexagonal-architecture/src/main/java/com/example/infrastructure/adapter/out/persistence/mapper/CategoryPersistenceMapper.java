package com.example.infrastructure.adapter.out.persistence.mapper;

import com.example.domain.model.Category;
import com.example.infrastructure.adapter.out.persistence.entity.CategoryJpaEntity;

/**
 * Traductor del adaptador de persistencia: entidad JPA ↔ entidad de dominio.
 * Mantiene al hexágono libre de detalles de BD (nombres de columna, tipos SQL...).
 */
public final class CategoryPersistenceMapper {

    private CategoryPersistenceMapper() {
    }

    /** Dominio → JPA (para guardar). */
    public static CategoryJpaEntity toEntity(Category category) {
        CategoryJpaEntity entity = new CategoryJpaEntity();
        entity.setId(category.getId());
        entity.setName(category.getName());
        entity.setDescription(category.getDescription());
        entity.setActive(category.isActive());
        entity.setPriority(category.getPriority());
        entity.setCreatedAt(category.getCreatedAt());
        entity.setUpdatedAt(category.getUpdatedAt());
        return entity;
    }

    /** JPA → Dominio (reconstituye la entidad inmutable). */
    public static Category toDomain(CategoryJpaEntity entity) {
        return Category.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.isActive(),
                entity.getPriority(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
