package com.example.infrastructure.persistence.adapter;

import com.example.domain.model.Category;
import com.example.domain.repository.CategoryRepository;
import com.example.infrastructure.persistence.mapper.CategoryPersistenceMapper;
import com.example.infrastructure.persistence.repository.CategoryJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * Adaptador de persistencia: IMPLEMENTA el gateway definido por el dominio.
 *
 * Es la materialización de la Inversión de Dependencias:
 * la capa de aplicación depende de la interfaz del dominio,
 * y Spring inyecta esta implementación sin que el núcleo la conozca.
 */
@Component
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final CategoryJpaRepository jpaRepository;

    public CategoryRepositoryAdapter(CategoryJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Category save(Category category) {
        var saved = jpaRepository.save(CategoryPersistenceMapper.toEntity(category));
        return CategoryPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Category> findById(Long id) {
        return jpaRepository.findById(id).map(CategoryPersistenceMapper::toDomain);
    }

    @Override
    public List<Category> findAll() {
        return jpaRepository.findAll().stream()
                .map(CategoryPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
