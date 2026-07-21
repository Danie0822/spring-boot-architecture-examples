package com.example.service;

import com.example.exception.AppException;
import com.example.model.Category;
import com.example.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Servicio de negocio — capa SERVICE de la arquitectura MVC por capas.
 *
 * A diferencia de Clean/Hexagonal, aquí la lógica de negocio NO está en
 * entidades de dominio inmutables sino EN este servicio anotado con @Service.
 * La entidad Category es un simple contenedor de datos JPA (modelo anémico).
 * Los métodos devuelven la entidad; el mapeo a DTO por versión (v1/v2) lo
 * hace cada controlador — así UN servicio sirve a ambas versiones de la API.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    @Transactional(readOnly = true)
    public List<Category> getAll() {
        log.debug("Listando todas las categorías");
        return categoryRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Category getById(Long id) {
        log.debug("Buscando categoría por id: {}", id);
        return categoryRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Categoría no encontrada con id: " + id));
    }

    public Category create(String name, String description, Integer priority) {
        log.debug("Creando categoría: {}", name);

        // Reglas de negocio en el servicio (no en la entidad, estilo clásico)
        if (name == null || name.isBlank()) {
            throw AppException.badRequest("El nombre es obligatorio");
        }
        if (priority != null && priority < 0) {
            throw AppException.badRequest("La prioridad no puede ser negativa");
        }
        String normalizedName = name.trim();
        if (categoryRepository.existsByName(normalizedName)) {
            throw AppException.duplicate("Ya existe una categoría con el nombre: " + normalizedName);
        }

        int effectivePriority = (priority != null) ? priority : 0;  // v1 → valor por defecto

        Category category = Category.builder()
                .name(normalizedName)
                .description(description)
                .active(true)
                .priority(effectivePriority)
                .build();

        Category saved = categoryRepository.save(category);
        log.info("Categoría creada: id={}, name={}", saved.getId(), saved.getName());
        return saved;
    }

    public Category update(Long id, String name, String description, Boolean active, Integer priority) {
        log.debug("Actualizando categoría id={}", id);

        Category existing = getById(id);

        if (name != null && !name.isBlank()) {
            String normalizedName = name.trim();
            if (!normalizedName.equals(existing.getName())
                    && categoryRepository.existsByNameAndIdNot(normalizedName, id)) {
                throw AppException.duplicate("Ya existe una categoría con el nombre: " + normalizedName);
            }
            existing.setName(normalizedName);
        }
        if (description != null) {
            existing.setDescription(description);
        }
        if (active != null) {
            existing.setActive(active);
        }
        // v1 envía priority=null → conserva el valor actual; v2 envía el nuevo valor
        if (priority != null) {
            if (priority < 0) {
                throw AppException.badRequest("La prioridad no puede ser negativa");
            }
            existing.setPriority(priority);
        }

        Category updated = categoryRepository.save(existing);
        log.info("Categoría actualizada: id={}, name={}", updated.getId(), updated.getName());
        return updated;
    }

    public void delete(Long id) {
        log.debug("Eliminando categoría id={}", id);
        Category existing = getById(id);
        categoryRepository.delete(existing);
        log.info("Categoría eliminada: id={}", id);
    }
}
