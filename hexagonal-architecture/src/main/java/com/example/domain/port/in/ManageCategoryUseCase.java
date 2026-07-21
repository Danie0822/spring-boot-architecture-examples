package com.example.domain.port.in;

import com.example.domain.model.Category;

import java.util.List;

/**
 * PUERTO DE ENTRADA (driving port / primary port).
 *
 * Define lo que el hexágono OFRECE al exterior: las operaciones del negocio.
 * TODOS los adaptadores de entrada (REST v1, REST v2, un futuro CLI, Kafka...)
 * llaman a este mismo puerto; ninguno conoce la implementación interna.
 *
 * Se usan Commands (records) para los datos de entrada: es el lenguaje
 * del hexágono, no el de ningún framework web.
 *
 * Nota de versionamiento: 'priority' es Integer opcional en los Commands.
 * El adaptador v1 lo envía null (desconoce el campo) y el adaptador v2
 * envía el valor informado: UN SOLO puerto sirve a ambas versiones.
 */
public interface ManageCategoryUseCase {

    Category createCategory(CreateCategoryCommand command);

    Category getCategoryById(Long id);

    List<Category> getAllCategories();

    Category updateCategory(Long id, UpdateCategoryCommand command);

    void deleteCategory(Long id);

    /** Comando de creación: datos necesarios para registrar una categoría. */
    record CreateCategoryCommand(String name,
                                 String description,
                                 Integer priority) {   // null → valor por defecto (0)
    }

    /** Comando de actualización: campos modificables; null = "mantener el valor actual". */
    record UpdateCategoryCommand(String name,
                                 String description,
                                 Boolean active,
                                 Integer priority) {
    }
}
