package com.example.domain.repository;

import com.example.domain.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * Gateway de persistencia definido por el DOMINIO (Dependency Inversion).
 *
 * El dominio declara QUÉ necesita; la infraestructura decide CÓMO cumplirlo
 * (SQL Server vía JPA, pero podría ser un mock en tests, otra BD, etc.).
 * Así la dependencia apunta hacia adentro: infraestructura → dominio.
 */
public interface CategoryRepository {

    Category save(Category category);

    Optional<Category> findById(Long id);

    List<Category> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);
}
