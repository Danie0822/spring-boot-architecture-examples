package com.example.domain.model;

import com.example.domain.exception.DomainValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests del dominio: se ejecutan SIN Spring ni base de datos.
 * Demuestra la mayor ventaja de Clean Architecture: el núcleo es testeable en aislamiento.
 */
class CategoryTest {

    @Test
    void creacionEstiloV1AplicaPrioridadPorDefecto() {
        Category category = Category.create("  Tecnología  ", "Gadgets y electrónica");

        assertEquals("Tecnología", category.getName());          // normalización (trim)
        assertTrue(category.isActive());                          // activa por defecto
        assertEquals(Category.DEFAULT_PRIORITY, category.getPriority()); // 0: v1 no conoce priority
    }

    @Test
    void creacionEstiloV2AceptaPrioridad() {
        Category category = Category.create("Hogar", "Artículos del hogar", 5);

        assertEquals(5, category.getPriority());
    }

    @Test
    void rechazaNombreVacio() {
        assertThrows(DomainValidationException.class,
                () -> Category.create("   ", "descripción"));
    }

    @Test
    void rechazaPrioridadNegativa() {
        assertThrows(DomainValidationException.class,
                () -> Category.create("Hogar", "descripción", -1));
    }

    @Test
    void laActualizacionV1ConservaLaPrioridadExistente() {
        Category creadaEnV2 = Category.create("Deportes", "Artículos deportivos", 7);

        // Un cliente v1 actualiza sin conocer 'priority': no debe perderse el valor
        Category actualizada = creadaEnV2.withUpdates("Deportes y aire libre", null, true);

        assertEquals("Deportes y aire libre", actualizada.getName());
        assertEquals(7, actualizada.getPriority());               // se conserva
        assertEquals("Deportes", creadaEnV2.getName());           // el original no muta (inmutable)
    }
}
