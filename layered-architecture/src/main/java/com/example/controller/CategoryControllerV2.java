package com.example.controller;

import com.example.dto.request.v2.CategoryRequestV2;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.v2.CategoryResponseV2;
import com.example.model.Category;
import com.example.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Controlador REST de la API **v2**: nuevo contrato CON el campo 'priority'.
 *
 * Mismo CategoryService que v1. Solo cambia este controlador y sus DTOs.
 * Añadir una versión de API en MVC por capas = añadir un controlador nuevo
 * reutilizando el mismo servicio y repositorio.
 */
@Tag(name = "Categorías v2", description = "CRUD de categorías — contrato v2 con priority")
@SecurityRequirement(name = "basicAuth")
@RestController
@RequestMapping("/api/v2/categories")
@RequiredArgsConstructor
public class CategoryControllerV2 {

    private final CategoryService categoryService;

    @Operation(summary = "Crear una categoría con prioridad")
    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<CategoryResponseV2>> create(@Valid @RequestBody CategoryRequestV2 request) {
        Category created = categoryService.create(
                request.name(), request.description(), request.priority());
        return ResponseEntity
                .created(URI.create("/api/v2/categories/" + created.getId()))
                .body(ApiResponse.success("Categoría creada exitosamente", CategoryResponseV2.from(created)));
    }

    @Operation(summary = "Consultar una categoría por ID (incluye prioridad)")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Client')")
    public ResponseEntity<ApiResponse<CategoryResponseV2>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Categoría obtenida exitosamente",
                CategoryResponseV2.from(categoryService.getById(id))));
    }

    @Operation(summary = "Listar todas las categorías (incluye prioridad)")
    @GetMapping
    @PreAuthorize("hasAnyRole('Admin','Client')")
    public ResponseEntity<ApiResponse<List<CategoryResponseV2>>> list() {
        List<CategoryResponseV2> categories = categoryService.getAll().stream()
                .map(CategoryResponseV2::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Categorías obtenidas exitosamente", categories));
    }

    @Operation(summary = "Actualizar una categoría (incluye prioridad)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<CategoryResponseV2>> update(@PathVariable Long id,
                                                                  @Valid @RequestBody CategoryRequestV2 request) {
        Category updated = categoryService.update(
                id, request.name(), request.description(), request.active(), request.priority());
        return ResponseEntity.ok(ApiResponse.success("Categoría actualizada exitosamente",
                CategoryResponseV2.from(updated)));
    }

    @Operation(summary = "Eliminar una categoría")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Categoría eliminada exitosamente", null));
    }
}
