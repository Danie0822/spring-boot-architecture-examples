package com.example.repository;

import com.example.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA: acceso directo a datos.
 * En la arquitectura MVC por capas, el repositorio es usado directamente
 * por el servicio (@Service) sin interfaces de dominio intermedias.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Para validar unicidad al crear. */
    boolean existsByName(String name);

    /** Para validar unicidad al actualizar (mismo nombre, distinto id = duplicado). */
    boolean existsByNameAndIdNot(String name, Long id);
}
