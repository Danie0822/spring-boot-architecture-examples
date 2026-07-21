package com.example.infrastructure.adapter.out.persistence;

import com.example.domain.model.Category;
import com.example.domain.port.out.CategoryRepositoryPort;
import com.example.infrastructure.adapter.out.persistence.mapper.CategoryPersistenceMapper;
import com.example.infrastructure.adapter.out.persistence.repository.CategoryJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * ADAPTADOR DE SALIDA (driven adapter): implementa el puerto de salida
 * usando Spring Data JPA contra SQL Server.
 *
 * Para migrar a otra tecnología (otra BD, API externa) basta con crear
 * OTRO adaptador que implemente CategoryRepositoryPort. El hexágono
 * no se entera: esa es la promesa de Ports & Adapters.
 */
@Component
public class CategoryPersistenceAdapter implements CategoryRepositoryPort {

    private final CategoryJpaRepository jpaRepository;

    public CategoryPersistenceAdapter(CategoryJpaRepository jpaRepository) {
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
