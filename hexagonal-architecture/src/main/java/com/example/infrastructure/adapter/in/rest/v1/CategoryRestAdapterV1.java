package com.example.infrastructure.adapter.in.rest.v1;

import com.example.domain.model.Category;
import com.example.domain.port.in.ManageCategoryUseCase;
import com.example.domain.port.in.ManageCategoryUseCase.CreateCategoryCommand;
import com.example.domain.port.in.ManageCategoryUseCase.UpdateCategoryCommand;
import com.example.infrastructure.adapter.in.rest.v1.dto.CategoryRequestV1;
import com.example.infrastructure.adapter.in.rest.v1.dto.CategoryResponseV1;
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
 * ADAPTADOR DE ENTRADA de la API **v1**: contrato ORIGINAL (sin 'priority').
 *
 * Depende SOLO del puerto de entrada (ManageCategoryUseCase). Siempre envía
 * priority = null en los Commands: v1 desconoce ese campo y el hexágono
 * aplica el valor por defecto. Se mantiene intacto aunque exista v2.
 */
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryRestAdapterV1 {

    private final ManageCategoryUseCase manageCategoryUseCase;

    public CategoryRestAdapterV1(ManageCategoryUseCase manageCategoryUseCase) {
        this.manageCategoryUseCase = manageCategoryUseCase;
    }

    /** POST /api/v1/categories — crea una categoría (201 Created + Location). */
    @PostMapping
    public ResponseEntity<CategoryResponseV1> create(@Valid @RequestBody CategoryRequestV1 request) {
        Category created = manageCategoryUseCase.createCategory(
                new CreateCategoryCommand(request.name(), request.description(), null));
        return ResponseEntity
                .created(URI.create("/api/v1/categories/" + created.getId()))
                .body(CategoryResponseV1.from(created));
    }

    /** GET /api/v1/categories/{id} — consulta una categoría (200 OK / 404). */
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponseV1> getById(@PathVariable Long id) {
        return ResponseEntity.ok(CategoryResponseV1.from(manageCategoryUseCase.getCategoryById(id)));
    }

    /** GET /api/v1/categories — lista todas las categorías (200 OK). */
    @GetMapping
    public ResponseEntity<List<CategoryResponseV1>> list() {
        List<CategoryResponseV1> categories = manageCategoryUseCase.getAllCategories().stream()
                .map(CategoryResponseV1::from)
                .toList();
        return ResponseEntity.ok(categories);
    }

    /** PUT /api/v1/categories/{id} — actualiza nombre/descripción/activo (200 OK / 404). */
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseV1> update(@PathVariable Long id,
                                                     @Valid @RequestBody CategoryRequestV1 request) {
        Category updated = manageCategoryUseCase.updateCategory(id,
                new UpdateCategoryCommand(request.name(), request.description(), request.active(), null));
        return ResponseEntity.ok(CategoryResponseV1.from(updated));
    }

    /** DELETE /api/v1/categories/{id} — elimina una categoría (204 No Content / 404). */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        manageCategoryUseCase.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
