package com.example.domain.port.out;

import com.example.domain.model.Category;

import java.util.List;
import java.util.Optional;

/**
 * PUERTO DE SALIDA (driven port / secondary port).
 *
 * Define lo que el hexágono NECESITA del exterior para persistir.
 * Un adaptador de salida (JPA/SQL Server, un stub en tests...) lo implementa.
 * Cambiar de base de datos = cambiar de adaptador, sin tocar el hexágono.
 */
public interface CategoryRepositoryPort {

    Category save(Category category);

    Optional<Category> findById(Long id);

    List<Category> findAll();

    boolean existsById(Long id);

    void deleteById(Long id);
}
