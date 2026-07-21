package com.example.application.service;

import com.example.domain.exception.CategoryNotFoundException;
import com.example.domain.model.Category;
import com.example.domain.repository.CategoryRepository;

import java.util.List;

/**
 * Servicio de aplicación: los casos de uso del CRUD de categorías.
 *
 * NOTA DE DISEÑO — ¿1 clase por caso de uso o un servicio con N métodos?
 * "Un caso de uso = una clase" es una CONVENCIÓN popular, no una regla de
 * Clean Architecture. Lo que el patrón sí exige (y aquí se cumple):
 *   · vive en la capa application/
 *   · depende SOLO del gateway del dominio (CategoryRepository)
 *   · cero anotaciones de framework (el wiring está en infrastructure/config)
 *
 * Se agrupa en un solo servicio porque TODAS las operaciones comparten la
 * misma dependencia. Si mañana una operación necesita colaboradores propios
 * (p. ej. notificar por email al crear), esa operación se extrae a su clase.
 *
 * 'priority' viaja como Integer opcional: v1 pasa null y v2 el valor;
 * así UN SOLO servicio sirve a ambas versiones de la API.
 */
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    /** Caso de uso: registrar una nueva categoría. */
    public Category create(String name, String description, Integer priority) {
        Category category = (priority == null)
                ? Category.create(name, description)            // camino v1
                : Category.create(name, description, priority); // camino v2
        // La validación de negocio ya ocurrió en Category.create(...); aquí solo orquestamos.
        return categoryRepository.save(category);
    }

    /** Caso de uso: consultar una categoría por su identificador. */
    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    /** Caso de uso: listar todas las categorías. */
    public List<Category> list() {
        return categoryRepository.findAll();
    }

    /** Caso de uso: actualizar una categoría (null = "mantener el valor actual"). */
    public Category update(Long id, String name, String description, Boolean active, Integer priority) {
        Category existing = getById(id);

        // withUpdates vuelve a validar las invariantes de negocio
        Category updated = existing.withUpdates(
                name != null ? name : existing.getName(),
                description != null ? description : existing.getDescription(),
                active != null ? active : existing.isActive(),
                priority != null ? priority : existing.getPriority()
        );

        return categoryRepository.save(updated);
    }

    /** Caso de uso: eliminar una categoría por id. */
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        categoryRepository.deleteById(id);
    }
}
