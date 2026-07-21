package com.example.application.service;

import com.example.domain.exception.CategoryNotFoundException;
import com.example.domain.exception.DomainValidationException;
import com.example.domain.model.Category;
import com.example.domain.port.in.ManageCategoryUseCase.CreateCategoryCommand;
import com.example.domain.port.in.ManageCategoryUseCase.UpdateCategoryCommand;
import com.example.domain.port.out.CategoryRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test del hexágono con un ADAPTADOR FALSO en memoria.
 *
 * Demuestra la gran ventaja de Ports & Adapters: se prueba toda la lógica
 * de negocio sin Spring, sin SQL Server y sin Docker (ideal para CI).
 */
class CategoryServiceTest {

    /** Adaptador de salida falso: implementa el puerto con un Map en memoria. */
    static class InMemoryCategoryRepository implements CategoryRepositoryPort {
        private final Map<Long, Category> store = new HashMap<>();
        private final AtomicLong sequence = new AtomicLong(0);

        @Override
        public Category save(Category category) {
            Long id = category.getId() != null ? category.getId() : sequence.incrementAndGet();
            Category persisted = Category.reconstitute(id, category.getName(), category.getDescription(),
                    category.isActive(), category.getPriority(), LocalDateTime.now(), category.getUpdatedAt());
            store.put(id, persisted);
            return persisted;
        }

        @Override
        public Optional<Category> findById(Long id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public List<Category> findAll() {
            return new ArrayList<>(store.values());
        }

        @Override
        public boolean existsById(Long id) {
            return store.containsKey(id);
        }

        @Override
        public void deleteById(Long id) {
            store.remove(id);
        }
    }

    private final CategoryService service = new CategoryService(new InMemoryCategoryRepository());

    @Test
    void creacionDesdeV1AplicaPrioridadPorDefecto() {
        // El adaptador v1 siempre envía priority = null
        Category creada = service.createCategory(new CreateCategoryCommand("Tecnología", "Gadgets", null));

        assertEquals(1L, creada.getId());
        assertEquals(0, creada.getPriority());
        assertEquals(1, service.getAllCategories().size());
    }

    @Test
    void creacionDesdeV2GuardaLaPrioridad() {
        Category creada = service.createCategory(new CreateCategoryCommand("Hogar", null, 5));

        assertEquals(5, creada.getPriority());
    }

    @Test
    void lanzaNotFoundCuandoLaCategoriaNoExiste() {
        assertThrows(CategoryNotFoundException.class, () -> service.getCategoryById(999L));
    }

    @Test
    void rechazaComandoInvalidoSegunReglasDeNegocio() {
        assertThrows(DomainValidationException.class,
                () -> service.createCategory(new CreateCategoryCommand(" ", null, null)));
    }

    @Test
    void actualizacionDesdeV1ConservaLaPrioridad() {
        Category creada = service.createCategory(new CreateCategoryCommand("Deportes", null, 7));

        // Un cliente v1 actualiza sin conocer 'priority' (la envía null): no debe perderse
        Category actualizada = service.updateCategory(creada.getId(),
                new UpdateCategoryCommand("Deportes y aire libre", null, null, null));

        assertEquals("Deportes y aire libre", actualizada.getName());
        assertEquals(7, actualizada.getPriority());
    }

    @Test
    void eliminaUnaCategoriaExistente() {
        Category creada = service.createCategory(new CreateCategoryCommand("Juguetes", null, null));

        service.deleteCategory(creada.getId());

        assertThrows(CategoryNotFoundException.class, () -> service.getCategoryById(creada.getId()));
    }
}
