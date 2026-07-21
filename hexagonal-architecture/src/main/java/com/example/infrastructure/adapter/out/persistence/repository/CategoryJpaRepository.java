package com.example.infrastructure.adapter.out.persistence.repository;

import com.example.infrastructure.adapter.out.persistence.entity.CategoryJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA: detalle técnico interno del adaptador de salida.
 * Nadie fuera de este adaptador lo conoce.
 */
public interface CategoryJpaRepository extends JpaRepository<CategoryJpaEntity, Long> {
}
