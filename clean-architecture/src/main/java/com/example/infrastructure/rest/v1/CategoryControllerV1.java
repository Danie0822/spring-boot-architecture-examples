package com.example.infrastructure.rest.v1;

import com.example.application.dto.v1.CategoryRequestV1;
import com.example.application.dto.v1.CategoryResponseV1;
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
 * Controlador REST de la API **v1**: contrato ORIGINAL (sin 'priority').
 *
 * Se mantiene intacto aunque exista v2: los consumidores antiguos no se rompen.
 * Observa que SIEMPRE pasa priority = null al servicio: v1 desconoce
 * ese campo, y el dominio aplica el valor por defecto.
 */
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryControllerV1 {

    private final CategoryService categoryService;

    public CategoryControllerV1(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    /** POST /api/v1/categories — crea una categoría (201 Created + Location). */
    @PostMapping
    public ResponseEntity<CategoryResponseV1> create(@Valid @RequestBody CategoryRequestV1 request) {
        Category created = categoryService.create(request.name(), request.description(), null);
        return ResponseEntity
                .created(URI.create("/api/v1/categories/" + created.getId()))
                .body(CategoryResponseV1.from(created));
    }

    /** GET /api/v1/categories/{id} — consulta una categoría (200 OK / 404). */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseV1> getById(@PathVariable Long id) {
        return ResponseEntity.ok(CategoryResponseV1.from(categoryService.getById(id)));
    }

    /** GET /api/v1/categories — lista todas las categorías (200 OK). */
    @GetMapping
    public ResponseEntity<List<CategoryResponseV1>> list() {
        List<CategoryResponseV1> categories = categoryService.list().stream()
                .map(CategoryResponseV1::from)
                .toList();
        return ResponseEntity.ok(categories);
    }

    /** PUT /api/v1/categories/{id} — actualiza nombre/descripción/activo (200 OK / 404). */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseV1> update(@PathVariable Long id,
                                                     @Valid @RequestBody CategoryRequestV1 request) {
        Category updated = categoryService.update(
                id, request.name(), request.description(), request.active(), null);
        return ResponseEntity.ok(CategoryResponseV1.from(updated));
    }

    /** DELETE /api/v1/categories/{id} — elimina una categoría (204 No Content / 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
