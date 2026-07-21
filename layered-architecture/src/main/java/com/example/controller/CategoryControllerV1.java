package com.example.controller;

import com.example.dto.request.v1.CategoryRequestV1;
import com.example.dto.response.ApiResponse;
import com.example.dto.response.v1.CategoryResponseV1;
import com.example.model.Category;
import com.example.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

/**
 * Controlador REST de la API **v1**: contrato original (sin 'priority').
 *
 * Estilo MVC clásico: Controller → Service → Repository → DB.
 * Los métodos de escritura requieren ROLE_Admin; los GET requieren
 * autenticación pero ambos roles tienen acceso.
 */
@Tag(name = "Categorías v1", description = "CRUD de categorías — contrato original sin priority")
@SecurityRequirement(name = "basicAuth")
@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryControllerV1 {

    private final CategoryService categoryService;

    @Operation(summary = "Crear una categoría")
    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<CategoryResponseV1>> create(@Valid @RequestBody CategoryRequestV1 request) {
        Category created = categoryService.create(request.name(), request.description(), null);
        return ResponseEntity
                .created(URI.create("/api/v1/categories/" + created.getId()))
                .body(ApiResponse.success("Categoría creada exitosamente", CategoryResponseV1.from(created)));
    }

    @Operation(summary = "Consultar una categoría por ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('Admin','Client')")
    public ResponseEntity<ApiResponse<CategoryResponseV1>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Categoría obtenida exitosamente",
                CategoryResponseV1.from(categoryService.getById(id))));
    }

    @Operation(summary = "Listar todas las categorías")
    @GetMapping
    @PreAuthorize("hasAnyRole('Admin','Client')")
    public ResponseEntity<ApiResponse<List<CategoryResponseV1>>> list() {
        List<CategoryResponseV1> categories = categoryService.getAll().stream()
                .map(CategoryResponseV1::from)
                .toList();
        return ResponseEntity.ok(ApiResponse.success("Categorías obtenidas exitosamente", categories));
    }

    @Operation(summary = "Actualizar una categoría")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<CategoryResponseV1>> update(@PathVariable Long id,
                                                                  @Valid @RequestBody CategoryRequestV1 request) {
        Category updated = categoryService.update(
                id, request.name(), request.description(), request.active(), null);
        return ResponseEntity.ok(ApiResponse.success("Categoría actualizada exitosamente",
                CategoryResponseV1.from(updated)));
    }

    @Operation(summary = "Eliminar una categoría")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Categoría eliminada exitosamente", null));
    }
}
