package com.example.application.service;

import com.example.domain.exception.CategoryNotFoundException;
import com.example.domain.model.Category;
import com.example.domain.port.in.ManageCategoryUseCase;
import com.example.domain.port.out.CategoryRepositoryPort;

import java.util.List;

/**
 * Servicio de aplicación: IMPLEMENTA el puerto de entrada y USA el puerto de salida.
 *
 * Es el corazón del hexágono: orquesta las reglas de negocio del dominio.
 * No sabe si lo invoca el REST v1, el REST v2 o un job; tampoco sabe si
 * persiste en SQL Server o en memoria. Esa es la esencia de Ports & Adapters.
 */
public class CategoryService implements ManageCategoryUseCase {

    private final CategoryRepositoryPort categoryRepositoryPort;

    /** El puerto de salida se inyecta por constructor: fácil de mockear en tests. */
    public CategoryService(CategoryRepositoryPort categoryRepositoryPort) {
        this.categoryRepositoryPort = categoryRepositoryPort;
    }

    @Override
    public Category createCategory(CreateCategoryCommand command) {
        // priority null (viene de v1) → factory con valor por defecto
        Category category = (command.priority() == null)
                ? Category.create(command.name(), command.description())
                : Category.create(command.name(), command.description(), command.priority());
        // La validación de negocio ya ocurrió en Category.create(...); aquí solo orquestamos.
        return categoryRepositoryPort.save(category);
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepositoryPort.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepositoryPort.findAll();
    }

    @Override
    public Category updateCategory(Long id, UpdateCategoryCommand command) {
        Category existing = getCategoryById(id);

        // null en el comando = "mantener el valor actual"; withUpdates revalida las invariantes
        Category updated = existing.withUpdates(
                command.name() != null ? command.name() : existing.getName(),
                command.description() != null ? command.description() : existing.getDescription(),
                command.active() != null ? command.active() : existing.isActive(),
                command.priority() != null ? command.priority() : existing.getPriority()
        );
        return categoryRepositoryPort.save(updated);
    }

    @Override
    public void deleteCategory(Long id) {
        if (!categoryRepositoryPort.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        categoryRepositoryPort.deleteById(id);
    }
}
