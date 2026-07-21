package com.example.service;

import com.example.exception.AppException;
import com.example.model.Category;
import com.example.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Test del servicio usando Mockito (estilo clásico de pruebas en MVC por capas).
 *
 * Contrasta con Clean/Hexagonal, donde el dominio se prueba SIN mocks
 * (clases puras) y los adaptadores se sustituyen con stubs en memoria.
 * Aquí en cambio se mockea el repositorio Spring Data.
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void creaCategoriaV1ConPrioridadPorDefecto() {
        Category saved = Category.builder().id(1L).name("Tecnología").priority(0).active(true).build();
        when(categoryRepository.existsByName("Tecnología")).thenReturn(false);
        when(categoryRepository.save(any())).thenReturn(saved);

        Category result = categoryService.create("Tecnología", "Gadgets", null);

        assertEquals(1L, result.getId());
        assertEquals(0, result.getPriority()); // v1 → prioridad por defecto
    }

    @Test
    void creaCategoriaV2ConPrioridad() {
        Category saved = Category.builder().id(2L).name("Hogar").priority(7).active(true).build();
        when(categoryRepository.existsByName("Hogar")).thenReturn(false);
        when(categoryRepository.save(any())).thenReturn(saved);

        Category result = categoryService.create("Hogar", null, 7);

        assertEquals(7, result.getPriority());
    }

    @Test
    void rechazaNombreDuplicado() {
        when(categoryRepository.existsByName("Tecnología")).thenReturn(true);

        AppException ex = assertThrows(AppException.class,
                () -> categoryService.create("Tecnología", null, null));
        assertTrue(ex.getMessage().contains("Tecnología"));
    }

    @Test
    void rechazaPrioridadNegativa() {
        assertThrows(AppException.class,
                () -> categoryService.create("Test", null, -1));
    }

    @Test
    void actualizacionV1ConservaLaPrioridad() {
        Category existing = Category.builder().id(1L).name("Deportes").priority(7).active(true).build();
        Category saved = Category.builder().id(1L).name("Deportes y aire libre").priority(7).active(true).build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoryRepository.save(any())).thenReturn(saved);

        Category result = categoryService.update(1L, "Deportes y aire libre", null, null, null);

        assertEquals("Deportes y aire libre", result.getName());
        assertEquals(7, result.getPriority()); // v1 no envía priority → se conserva
    }

    @Test
    void eliminaUnaCategoriaExistente() {
        Category existing = Category.builder().id(1L).name("Test").build();
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(existing));

        categoryService.delete(1L);

        verify(categoryRepository).delete(existing);
    }
}
