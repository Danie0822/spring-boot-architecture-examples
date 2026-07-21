package com.example.infrastructure.persistence.repository;

import com.example.infrastructure.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA: detalle técnico de acceso a datos.
 * SOLO lo conoce el adaptador de persistencia; nunca sale de infraestructura.
 */
public interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, Long> {
}
