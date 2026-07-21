package com.example.infrastructure.rest.v2;

import com.example.application.dto.v2.CategoryRequestV2;
import com.example.application.dto.v2.CategoryResponseV2;
import com.example.application.service.CategoryService;
import com.example.domain.model.Category;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

/**
 * Controlador REST de la API **v2**: nuevo contrato CON el campo 'priority'.
 *
 * Claves del versionamiento por URL:
 *   · REUTILIZA el mismo servicio de aplicación que v1 (no se duplica lógica)
 *   · Solo cambian el contrato HTTP (DTOs) y este controlador
 *   · v1 sigue disponible para los consumidores que no han migrado
 */
@RestController
@RequestMapping("/api/v2/categories")
public class CategoryControllerV2 {

    private final CategoryService categoryService;

    public CategoryControllerV2(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** POST /api/v2/categories — crea una categoría con prioridad (201 Created + Location). */
    @PostMapping
    public ResponseEntity<CategoryResponseV2> create(@Valid @RequestBody CategoryRequestV2 request) {
        Category created = categoryService.create(
                request.name(), request.description(), request.priority());
        return ResponseEntity
                .created(URI.create("/api/v2/categories/" + created.getId()))
                .body(CategoryResponseV2.from(created));
    }

    /** GET /api/v2/categories/{id} — consulta una categoría incluyendo su prioridad. */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseV2> getById(@PathVariable Long id) {
        return ResponseEntity.ok(CategoryResponseV2.from(categoryService.getById(id)));
    }

    /** GET /api/v2/categories — lista todas las categorías con su prioridad. */
    @GetMapping
    public ResponseEntity<List<CategoryResponseV2>> list() {
        List<CategoryResponseV2> categories = categoryService.list().stream()
                .map(CategoryResponseV2::from)
                .toList();
        return ResponseEntity.ok(categories);
    }

    /** PUT /api/v2/categories/{id} — actualiza también la prioridad (200 OK / 404). */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseV2> update(@PathVariable Long id,
                                                     @Valid @RequestBody CategoryRequestV2 request) {
        Category updated = categoryService.update(
                id, request.name(), request.description(), request.active(), request.priority());
        return ResponseEntity.ok(CategoryResponseV2.from(updated));
    }

    /** DELETE /api/v2/categories/{id} — elimina una categoría (204 No Content / 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
